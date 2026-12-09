package org.example.event.dto;

import org.example.event.Event;
import org.example.event.EventType;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.UUID;

public record EventResponse(
        UUID id,
        String title,
        String description,
        OffsetDateTime startsAt,
        EventType type,
        Instant createdAt
) {
    public static EventResponse from(Event event) {
        return new EventResponse(
                event.getId(),
                event.getTitle(),
                event.getDescription(),
                event.getStartsAt(),
                event.getType(),
                event.getCreatedAt()
        );
    }
}
