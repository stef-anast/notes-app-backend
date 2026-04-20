package com.stefanast.notes.note;

import com.stefanast.notes.common.NotFoundException;
import com.stefanast.notes.note.dto.CheckboxItemDto;
import com.stefanast.notes.note.dto.NoteDto;
import com.stefanast.notes.note.dto.NoteRequest;
import com.stefanast.notes.user.User;
import com.stefanast.notes.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class NoteService {

    private final NoteRepository noteRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<NoteDto> list(Long ownerId, Collection<NoteType> types) {
        List<Note> notes = (types == null || types.isEmpty())
                ? noteRepository.findAllByOwnerIdOrderByIdAsc(ownerId)
                : noteRepository.findAllByOwnerIdAndTypeInOrderByIdAsc(ownerId, types);
        return notes.stream().map(NoteMapper::toDto).toList();
    }

    @Transactional(readOnly = true)
    public NoteDto get(Long ownerId, Long id) {
        return NoteMapper.toDto(loadOwned(ownerId, id));
    }

    @Transactional
    public NoteDto create(Long ownerId, NoteRequest req) {
        User owner = userRepository.getReferenceById(ownerId);
        Note note = Note.builder()
                .owner(owner)
                .title(req.title())
                .description(req.description())
                .type(req.type())
                .build();
        applyTypeSpecific(note, req);
        return NoteMapper.toDto(noteRepository.save(note));
    }

    @Transactional
    public NoteDto update(Long ownerId, Long id, NoteRequest req) {
        Note note = loadOwned(ownerId, id);
        note.setTitle(req.title());
        note.setDescription(req.description());
        note.setType(req.type());
        applyTypeSpecific(note, req);
        return NoteMapper.toDto(note);
    }

    @Transactional
    public NoteDto updateSelectedItems(Long ownerId, Long id, List<String> selectedItems) {
        Note note = loadOwned(ownerId, id);
        if (note.getType() != NoteType.CHECKBOX) {
            throw new IllegalStateException("Note is not a checkbox note");
        }
        Set<String> selected = selectedItems == null ? Set.of() : new HashSet<>(selectedItems);
        for (CheckboxItem item : note.getCheckboxItems()) {
            item.setSelected(selected.contains(item.getClientId()));
        }
        return NoteMapper.toDto(note);
    }

    @Transactional
    public void delete(Long ownerId, Long id) {
        Note note = loadOwned(ownerId, id);
        noteRepository.delete(note);
    }

    private Note loadOwned(Long ownerId, Long id) {
        return noteRepository.findByIdAndOwnerId(id, ownerId)
                .orElseThrow(() -> new NotFoundException("Note not found"));
    }

    private void applyTypeSpecific(Note note, NoteRequest req) {
        switch (req.type()) {
            case IMAGE -> {
                note.setImageUrl(req.imageUrl());
                note.setImageAlt(req.imageAlt());
                note.replaceCheckboxItems(List.of());
            }
            case CHECKBOX -> {
                note.setImageUrl(null);
                note.setImageAlt(null);
                Set<String> selected = req.selectedItems() == null
                        ? Set.of()
                        : new HashSet<>(req.selectedItems());
                List<CheckboxItem> items = new ArrayList<>();
                List<CheckboxItemDto> input = req.checkboxItems() == null ? List.of() : req.checkboxItems();
                for (CheckboxItemDto dto : input) {
                    String clientId = (dto.id() == null || dto.id().isBlank())
                            ? UUID.randomUUID().toString()
                            : dto.id();
                    items.add(CheckboxItem.builder()
                            .clientId(clientId)
                            .label(dto.label())
                            .selected(selected.contains(clientId))
                            .build());
                }
                note.replaceCheckboxItems(items);
            }
            case DEFAULT -> {
                note.setImageUrl(null);
                note.setImageAlt(null);
                note.replaceCheckboxItems(List.of());
            }
        }
    }
}
