package org.example.submission.dto;

import org.example.submission.Submission;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public record SubmissionResponseDto(
        UUID id,
        UUID formId,
        Instant submittedAt,
        Map<String, String> answers
) {
    public static SubmissionResponseDto from(Submission submission) {
        return new SubmissionResponseDto(
                submission.getId(),
                submission.getForm().getId(),
                submission.getSubmittedAt(),
                new LinkedHashMap<>(submission.getAnswers())
        );
    }
}
