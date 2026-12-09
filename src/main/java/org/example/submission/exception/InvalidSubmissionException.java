package org.example.submission.exception;

import org.example.validation.FieldValidationError;

import java.util.List;

/** Thrown when a submission's answers don't fit the form; holds every error, in form order. */
public class InvalidSubmissionException extends RuntimeException {

    private final List<FieldValidationError> errors;

    public InvalidSubmissionException(List<FieldValidationError> errors) {
        super("Invalid submission: " + errors);
        this.errors = List.copyOf(errors);
    }

    public List<FieldValidationError> getErrors() {
        return errors;
    }
}
