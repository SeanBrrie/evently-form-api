package org.example.form.exception;

import java.util.UUID;

public class FormNotFoundException extends RuntimeException {

    public FormNotFoundException(UUID eventId) {
        super("Form for event with id " + eventId + " not found");
    }
}
