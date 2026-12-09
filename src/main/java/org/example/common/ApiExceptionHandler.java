package org.example.common;

import org.example.submission.exception.InvalidSubmissionException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Turns validation failures into one JSON shape: a message plus an error per field.
 * Other errors (404, 409) are thrown as ResponseStatusException and handled by Spring itself.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    public record ValidationErrorResponse(String message, Map<String, String> errors) {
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
        Map<String, String> errors = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(error -> errors.putIfAbsent(error.getField(), error.getDefaultMessage()));
        return new ValidationErrorResponse("Invalid request", errors);
    }
}
