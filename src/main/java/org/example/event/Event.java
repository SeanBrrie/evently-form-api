package org.example.event;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.Date;
import java.util.UUID;

public class Event {
    private UUID id;
    private String title;
    private String description;
    private OffsetDateTime startsAt;
    private Instant createdAt;

    public Event(String title, String description, OffsetDateTime startsAt) {
        this.title = title;
        this.description = description;
        this.startsAt = startsAt;
    }
}
