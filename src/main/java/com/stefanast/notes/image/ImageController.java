package com.stefanast.notes.image;

import com.stefanast.notes.auth.AppUserPrincipal;
import com.stefanast.notes.common.NotFoundException;
import com.stefanast.notes.user.User;
import com.stefanast.notes.user.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/images")
@RequiredArgsConstructor
public class ImageController {

    private static final Set<String> ACCEPTED_TYPES = Set.of(
            MediaType.IMAGE_PNG_VALUE,
            MediaType.IMAGE_JPEG_VALUE,
            MediaType.IMAGE_GIF_VALUE,
            "image/webp",
            "image/svg+xml"
    );

    private final ImageRepository imageRepository;
    private final UserRepository userRepository;

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, Object>> upload(
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal AppUserPrincipal principal,
            HttpServletRequest request
    ) throws IOException {
        if (file == null || file.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "File is required"));
        }
        String contentType = file.getContentType();
        if (contentType == null || !ACCEPTED_TYPES.contains(contentType.toLowerCase())) {
            return ResponseEntity.badRequest().body(Map.of("message", "Unsupported image type: " + contentType));
        }

        User owner = userRepository.getReferenceById(principal.userId());
        Image image = Image.builder()
                .owner(owner)
                .contentType(contentType)
                .sizeBytes(file.getSize())
                .data(file.getBytes())
                .build();
        image = imageRepository.save(image);

        String url = ServletUriComponentsBuilder.fromRequestUri(request)
                .replacePath("/api/images/" + image.getId())
                .build()
                .toUriString();

        return ResponseEntity.ok(Map.of(
                "id", image.getId().toString(),
                "url", url,
                "contentType", image.getContentType(),
                "size", image.getSizeBytes()
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<byte[]> download(@PathVariable UUID id) {
        Image image = imageRepository.findById(id).orElseThrow(() -> new NotFoundException("Image not found"));
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(image.getContentType()));
        headers.setCacheControl("public, max-age=" + Duration.ofDays(30).toSeconds() + ", immutable");
        headers.setContentLength(image.getSizeBytes());
        return new ResponseEntity<>(image.getData(), headers, 200);
    }
}
