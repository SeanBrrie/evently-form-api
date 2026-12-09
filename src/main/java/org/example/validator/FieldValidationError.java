package org.example.validator;

public record FieldValidationError(String field, FieldErrorCode code, String message) {
}
