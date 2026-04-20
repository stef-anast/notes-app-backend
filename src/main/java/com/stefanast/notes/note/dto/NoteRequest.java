package com.stefanast.notes.note.dto;

import com.stefanast.notes.note.NoteType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record NoteRequest(
        @NotBlank @Size(max = 255) String title,
        @Size(max = 4000) String description,
        @NotNull NoteType type,
        @Size(max = 2048) String imageUrl,
        @Size(max = 255) String imageAlt,
        @Valid List<CheckboxItemDto> checkboxItems,
        List<String> selectedItems
) {}
