package org.example.common;

import org.example.validation.FieldErrorCode;
import org.example.validation.FieldValidationError;
import org.example.submission.exception.InvalidSubmissionException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.Set;

/**
 * Turns validation failures into one JSON shape: a message plus a list of field errors.
 * Other errors (404, 409) are thrown as ResponseStatusException and handled by Spring itself.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    // Bean Validation annotations that mean "this value is missing".
    private static final Set<String> MISSING = Set.of("NotNull", "NotBlank", "NotEmpty");

    public record ValidationErrorResponse(String message, List<FieldValidationError> errors) {
    }

    @ExceptionHandler(InvalidSubmissionException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ValidationErrorResponse handleInvalidSubmission(InvalidSubmissionException e) {
        return new ValidationErrorResponse("Invalid submission", e.getErrors());
    }

    /** Bean Validation failures on request bodies (@Valid), e.g. a missing title or answers. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ValidationErrorResponse handleInvalidRequest(MethodArgumentNotValidException e) {
        List<FieldValidationError> errors = e.getBindingResult().getFieldErrors().stream()
                .map(error -> new FieldValidationError(
                        error.getField(),
                        MISSING.contains(error.getCode()) ? FieldErrorCode.REQUIRED : FieldErrorCode.INVALID_VALUE,
                        error.getDefaultMessage()))
                .toList();
        return new ValidationErrorResponse("Invalid request", errors);
    }
}
