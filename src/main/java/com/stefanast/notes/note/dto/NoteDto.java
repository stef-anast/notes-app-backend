package com.stefanast.notes.note.dto;

import com.stefanast.notes.note.NoteType;

import java.util.List;

public record NoteDto(
        Long id,
        String title,
        String description,
        NoteType type,
        Integer typeOrdinal,
        String imageUrl,
        String imageAlt,
        List<CheckboxItemDto> checkboxItems,
        List<String> selectedItems
) {}
