package com.stefanast.notes.note;

import com.stefanast.notes.note.dto.CheckboxItemDto;
import com.stefanast.notes.note.dto.NoteDto;

import java.util.List;

final class NoteMapper {

    private NoteMapper() {}

    static NoteDto toDto(Note note) {
        List<CheckboxItem> items = note.getCheckboxItems();
        List<CheckboxItemDto> checkboxItems = (note.getType() == NoteType.CHECKBOX && items != null)
                ? items.stream().map(i -> new CheckboxItemDto(i.getClientId(), i.getLabel())).toList()
                : null;
        List<String> selectedItems = (note.getType() == NoteType.CHECKBOX && items != null)
                ? items.stream().filter(CheckboxItem::isSelected).map(CheckboxItem::getClientId).toList()
                : null;

        return new NoteDto(
                note.getId(),
                note.getTitle(),
                note.getDescription(),
                note.getType(),
                note.getType() != null ? note.getType().ordinal() : null,
                note.getType() == NoteType.IMAGE ? note.getImageUrl() : null,
                note.getType() == NoteType.IMAGE ? note.getImageAlt() : null,
                checkboxItems,
                selectedItems
        );
    }
}
