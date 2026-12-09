package org.example.form.exception;

import java.util.UUID;

public class FormAlreadyExistsException extends RuntimeException {

    public FormAlreadyExistsException(UUID eventId) {
        super("Event with id " + eventId + " already has a form");
    }
}
