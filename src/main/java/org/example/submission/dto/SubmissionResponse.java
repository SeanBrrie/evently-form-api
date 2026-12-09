package org.example.submission.dto;

import org.example.submission.Submission;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public record SubmissionResponse(
        UUID id,
        UUID formId,
        Instant submittedAt,
        Map<String, String> answers
) {
    public static SubmissionResponse from(Submission submission) {
        return new SubmissionResponse(
                submission.getId(),
                submission.getForm().getId(),
                submission.getSubmittedAt(),
                new LinkedHashMap<>(submission.getAnswers())
        );
    }
}
