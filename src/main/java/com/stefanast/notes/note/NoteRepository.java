package com.stefanast.notes.note;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface NoteRepository extends JpaRepository<Note, Long> {
    List<Note> findAllByOwnerIdOrderByIdAsc(Long ownerId);
    List<Note> findAllByOwnerIdAndTypeInOrderByIdAsc(Long ownerId, Collection<NoteType> types);
    Optional<Note> findByIdAndOwnerId(Long id, Long ownerId);
}
