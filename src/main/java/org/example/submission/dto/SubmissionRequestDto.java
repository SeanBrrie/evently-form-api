package org.example.submission.dto;

import jakarta.validation.constraints.NotNull;

import java.util.Map;

/** The answers by field key. Values stay untyped here; the form decides what each one must be. */
public record SubmissionRequestDto(
        @NotNull(message = "answers is required")
        Map<String, Object> answers
) {
}
