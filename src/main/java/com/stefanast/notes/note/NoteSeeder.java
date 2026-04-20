package com.stefanast.notes.note;

import com.stefanast.notes.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class NoteSeeder {

    private final NoteRepository noteRepository;

    @Transactional
    public void seedFor(User owner) {
        List<Note> notes = new ArrayList<>();

        notes.add(defaultNote(owner,
                "Professional Development Goals",
                "Strategic objectives for career advancement and skill enhancement. " +
                        "Focus areas include leadership development, technical certifications, " +
                        "and cross-functional collaboration opportunities."));

        notes.add(checkboxNote(owner,
                "Q4 Project Milestones",
                "Key deliverables and checkpoints for the quarterly objectives. " +
                        "Track progress and ensure timely completion.",
                List.of(
                        new SeedItem("research", "Complete market research analysis"),
                        new SeedItem("proposal", "Submit project proposal for review"),
                        new SeedItem("stakeholder", "Schedule stakeholder meetings"),
                        new SeedItem("documentation", "Update project documentation")
                ),
                Set.of("research")));

        notes.add(imageNote(owner,
                "Team Collaboration Workshop",
                "Documentation from our recent team building and collaboration workshop " +
                        "focused on improving communication and workflow efficiency.",
                "https://images.unsplash.com/photo-1521737604893-d14cc237f11d?q=80&w=2084&auto=format&fit=crop",
                "Team Collaboration Workshop"));

        notes.add(defaultNote(owner,
                "Strategic Planning Session",
                "Notes from the annual strategic planning meeting. Key initiatives include " +
                        "digital transformation, sustainability goals, employee engagement programs, " +
                        "and market expansion strategies for the upcoming fiscal year."));

        notes.add(checkboxNote(owner,
                "Client Meeting Preparation",
                "Essential preparation items for upcoming client presentations and meetings.",
                List.of(
                        new SeedItem("agenda", "Prepare meeting agenda"),
                        new SeedItem("materials", "Review presentation materials"),
                        new SeedItem("logistics", "Confirm meeting logistics"),
                        new SeedItem("followup", "Prepare follow-up action items")
                ),
                Set.of("agenda", "materials")));

        notes.add(defaultNote(owner,
                "Innovation Brainstorming",
                "Creative ideas for process improvement and innovation initiatives. " +
                        "Exploring opportunities for automation, efficiency gains, and enhanced " +
                        "customer experience delivery."));

        notes.add(imageNote(owner,
                "Professional Office Environment",
                "Modern office workspace promoting collaboration and productivity. " +
                        "An example of effective workplace design and organization.",
                "https://images.unsplash.com/photo-1497366216548-37526070297c?q=80&w=2069&auto=format&fit=crop",
                "Professional Office Environment"));

        notes.add(imageNote(owner,
                "Business Analytics Dashboard",
                "Visual representation of key performance indicators and business metrics " +
                        "for data-driven decision making and strategic planning.",
                "https://images.unsplash.com/photo-1551288049-bebda4e38f71?q=80&w=2070&auto=format&fit=crop",
                "Business Analytics Dashboard"));

        noteRepository.saveAll(notes);
    }

    private Note defaultNote(User owner, String title, String description) {
        return Note.builder()
                .owner(owner)
                .type(NoteType.DEFAULT)
                .title(title)
                .description(description)
                .build();
    }

    private Note imageNote(User owner, String title, String description, String imageUrl, String imageAlt) {
        return Note.builder()
                .owner(owner)
                .type(NoteType.IMAGE)
                .title(title)
                .description(description)
                .imageUrl(imageUrl)
                .imageAlt(imageAlt)
                .build();
    }

    private Note checkboxNote(User owner, String title, String description,
                              List<SeedItem> items, Set<String> preselected) {
        Note note = Note.builder()
                .owner(owner)
                .type(NoteType.CHECKBOX)
                .title(title)
                .description(description)
                .build();

        List<CheckboxItem> entities = new ArrayList<>();
        for (SeedItem item : items) {
            entities.add(CheckboxItem.builder()
                    .clientId(item.clientId())
                    .label(item.label())
                    .selected(preselected.contains(item.clientId()))
                    .build());
        }
        note.replaceCheckboxItems(entities);
        return note;
    }

    private record SeedItem(String clientId, String label) {}
}
