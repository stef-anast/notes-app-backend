package com.stefanast.notes.note;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "checkbox_items", indexes = {
        @Index(name = "idx_checkbox_note", columnList = "note_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CheckboxItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "note_id", nullable = false)
    private Note note;

    @Column(name = "client_id", nullable = false, length = 64)
    private String clientId;

    @Column(nullable = false, length = 500)
    private String label;

    @Column(nullable = false)
    private boolean selected;

    @Column(nullable = false)
    private int position;
}
