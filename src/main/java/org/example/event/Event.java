package org.example.event;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "events")
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String title;

    @Column(length = 2000)
    private String description;

    @Column(nullable = false)
    private OffsetDateTime startsAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EventType type;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    protected Event() {
    }

    public Event(String title, String description, OffsetDateTime startsAt, EventType type) {
        this.title = title;
        this.description = description;
        this.startsAt = startsAt;
        this.type = type;
    }

    @PrePersist
    private void onCreate() {
        this.createdAt = Instant.now();
    }

    public void update(String title, String description, OffsetDateTime startsAt, EventType type) {
        this.title = title;
        this.description = description;
        this.startsAt = startsAt;
        this.type = type;
    }

    public UUID getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public OffsetDateTime getStartsAt() {
        return startsAt;
    }

    public EventType getType() {
        return type;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
