package org.example.event.exception;

import java.util.UUID;

/** Thrown when no event exists with the given id. */
public class EventNotFoundException extends RuntimeException {

    public EventNotFoundException(UUID eventId) {
        super("Event with id " + eventId + " not found");
    }
}
