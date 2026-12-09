package org.example.form.exception;

import java.util.UUID;

public class FormNotFoundException extends RuntimeException {

    private FormNotFoundException(String message) {
        super(message);
    }

    public static FormNotFoundException forEvent(UUID eventId) {
        return new FormNotFoundException("Form for event with id " + eventId + " not found");
    }
}
