package com.stefanast.notes.note;

import com.stefanast.notes.user.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "notes", indexes = {
        @Index(name = "idx_notes_owner", columnList = "owner_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Note {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(length = 4000)
    private String description;

    @Enumerated(EnumType.ORDINAL)
    @Column(nullable = false)
    private NoteType type;

    @Column(name = "image_url", length = 2048)
    private String imageUrl;

    @Column(name = "image_alt", length = 255)
    private String imageAlt;

    @OneToMany(mappedBy = "note", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("position ASC")
    @Builder.Default
    private List<CheckboxItem> checkboxItems = new ArrayList<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        if (createdAt == null) createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    public void replaceCheckboxItems(List<CheckboxItem> items) {
        this.checkboxItems.clear();
        if (items != null) {
            for (int i = 0; i < items.size(); i++) {
                CheckboxItem item = items.get(i);
                item.setNote(this);
                item.setPosition(i);
                this.checkboxItems.add(item);
            }
        }
    }
}
