package org.example.event.dto;

import org.example.event.Event;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * What the API returns for an event. Keeps the JPA entity out of the JSON contract.
 */
public record EventResponse(
        UUID id,
        String title,
        String description,
        OffsetDateTime startsAt,
        Instant createdAt
) {
    public static EventResponse from(Event event) {
        return new EventResponse(
                event.getId(),
                event.getTitle(),
                event.getDescription(),
                event.getStartsAt(),
                event.getCreatedAt()
        );
    }
}
