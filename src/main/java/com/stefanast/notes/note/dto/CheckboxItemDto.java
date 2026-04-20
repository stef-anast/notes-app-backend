package com.stefanast.notes.note.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CheckboxItemDto(
        @Size(max = 64) String id,
        @NotBlank @Size(max = 500) String label
) {}
