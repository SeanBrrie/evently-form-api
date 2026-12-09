package org.example.form.exception;

import java.util.UUID;

public class FormNotFoundException extends RuntimeException {

    private FormNotFoundException(String message) {
        super(message);
    }

    /** The event exists but has no form yet, or the event doesn't exist. */
    public static FormNotFoundException forEvent(UUID eventId) {
        return new FormNotFoundException("Form for event with id " + eventId + " not found");
    }

    /** No form exists with the given id. */
    public static FormNotFoundException withId(UUID formId) {
        return new FormNotFoundException("Form with id " + formId + " not found");
    }
}
