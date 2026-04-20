package com.stefanast.notes.note;

import com.stefanast.notes.auth.AppUserPrincipal;
import com.stefanast.notes.note.dto.NoteDto;
import com.stefanast.notes.note.dto.NoteRequest;
import com.stefanast.notes.note.dto.SelectedItemsRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.*;

@RestController
@RequestMapping("/api/notes")
@RequiredArgsConstructor
public class NoteController {

    private final NoteService noteService;

    @GetMapping
    public List<NoteDto> list(
            @AuthenticationPrincipal AppUserPrincipal principal,
            @RequestParam(name = "types", required = false) List<Integer> typeOrdinals
    ) {
        List<NoteType> types = null;
        if (typeOrdinals != null && !typeOrdinals.isEmpty()) {
            NoteType[] values = NoteType.values();
            types = new ArrayList<>();
            for (Integer ord : typeOrdinals) {
                if (ord == null || ord < 0 || ord >= values.length) {
                    throw new IllegalArgumentException("Invalid note type ordinal: " + ord);
                }
                types.add(values[ord]);
            }
        }
        return noteService.list(principal.userId(), types);
    }

    @GetMapping("/{id}")
    public NoteDto get(@AuthenticationPrincipal AppUserPrincipal principal, @PathVariable Long id) {
        return noteService.get(principal.userId(), id);
    }

    @PostMapping
    public ResponseEntity<NoteDto> create(
            @AuthenticationPrincipal AppUserPrincipal principal,
            @Valid @RequestBody NoteRequest req
    ) {
        NoteDto created = noteService.create(principal.userId(), req);
        return ResponseEntity.created(URI.create("/api/notes/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    public NoteDto update(
            @AuthenticationPrincipal AppUserPrincipal principal,
            @PathVariable Long id,
            @Valid @RequestBody NoteRequest req
    ) {
        return noteService.update(principal.userId(), id, req);
    }

    @PatchMapping("/{id}/selected-items")
    public NoteDto updateSelectedItems(
            @AuthenticationPrincipal AppUserPrincipal principal,
            @PathVariable Long id,
            @Valid @RequestBody SelectedItemsRequest req
    ) {
        return noteService.updateSelectedItems(principal.userId(), id, req.selectedItems());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal AppUserPrincipal principal,
            @PathVariable Long id
    ) {
        noteService.delete(principal.userId(), id);
        return ResponseEntity.noContent().build();
    }
}
