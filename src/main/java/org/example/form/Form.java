package org.example.form;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import org.example.event.Event;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "forms")
public class Form {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(optional = false)
    @JoinColumn(name = "event_id", nullable = false, unique = true)
    private Event event;

    @Column(nullable = false)
    private String title;

    /** After this moment the form no longer accepts submissions. */
    @Column(nullable = false)
    private Instant closesAt;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @OneToMany(mappedBy = "form", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position")
    private List<FormField> fields = new ArrayList<>();

    // Required by JPA; not meant to be used by application code.
    protected Form() {
    }

    public Form(Event event, String title, Instant closesAt) {
        this.event = event;
        this.title = title;
        this.closesAt = closesAt;
    }

    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now();
    }

    /** Adds a field at the end of the form; its position is its index in the list. */
    public void addField(FormField field) {
        field.attachTo(this, fields.size());
        fields.add(field);
    }

    /** Whether submissions are still accepted at the given moment. */
    public boolean isOpen(Instant now) {
        return now.isBefore(closesAt);
    }

    public UUID getId() {
        return id;
    }

    public Event getEvent() {
        return event;
    }

    public String getTitle() {
        return title;
    }

    public Instant getClosesAt() {
        return closesAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public List<FormField> getFields() {
        return Collections.unmodifiableList(fields);
    }
}
