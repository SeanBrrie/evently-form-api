package org.example.common;

import org.example.event.exception.EventNotFoundException;
import org.example.form.exception.FormAlreadyExistsException;
import org.example.form.exception.FormNotFoundException;
import org.example.submission.exception.FormClosedException;
import org.example.submission.exception.InvalidSubmissionException;
import org.example.validator.FieldErrorCode;
import org.example.validator.FieldValidationError;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.Set;

/**
 * Maps the API's exceptions to HTTP responses. Validation failures return a message plus a list of
 * field errors; not-found (404) and conflict (409) errors return just a message.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    // Bean Validation annotations that mean "this value is missing".
    private static final Set<String> MISSING = Set.of("NotNull", "NotBlank", "NotEmpty");

    public record ErrorResponse(String message) {
    }

    public record ValidationErrorResponse(String message, List<FieldValidationError> errors) {
    }

    @ExceptionHandler({EventNotFoundException.class, FormNotFoundException.class})
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleNotFound(RuntimeException e) {
        return new ErrorResponse(e.getMessage());
    }

    @ExceptionHandler({FormAlreadyExistsException.class, FormClosedException.class})
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handleConflict(RuntimeException e) {
        return new ErrorResponse(e.getMessage());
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
