package org.example.validation;

public record FieldValidationError(String field, FieldErrorCode code, String message) {
}
