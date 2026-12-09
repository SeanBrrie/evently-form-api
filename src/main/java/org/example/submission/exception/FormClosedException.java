package org.example.submission.exception;

import java.util.UUID;

public class FormClosedException extends RuntimeException {

    public FormClosedException(UUID eventId) {
        super("Form for event with id " + eventId + " is closed");
    }
}
