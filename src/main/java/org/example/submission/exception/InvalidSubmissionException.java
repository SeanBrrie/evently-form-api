package org.example.submission.exception;

import org.example.validator.FieldValidationError;

import java.util.List;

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
