package org.example.submission.exception;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Thrown when a submission's answers don't fit the form; holds one message per field key. */
public class InvalidSubmissionException extends RuntimeException {

    private final Map<String, String> errors;

    public InvalidSubmissionException(Map<String, String> errors) {
        super("Invalid submission: " + errors);
        // Keeps the form's field order, so errors read top to bottom like the form.
        this.errors = Collections.unmodifiableMap(new LinkedHashMap<>(errors));
    }

    public Map<String, String> getErrors() {
        return errors;
    }
}
