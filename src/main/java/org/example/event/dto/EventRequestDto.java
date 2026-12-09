package org.example.event.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import org.example.event.EventType;

import java.time.OffsetDateTime;

public record EventRequestDto(
        @NotBlank(message = "title is required")
        @Size(max = 255, message = "title must be at most 255 characters")
        String title,

        @Size(max = 2000, message = "description must be at most 2000 characters")
        String description,

        @NotNull(message = "startsAt is required")
        OffsetDateTime startsAt,

        @NotNull(message = "type is required")
        EventType type
) {
}
