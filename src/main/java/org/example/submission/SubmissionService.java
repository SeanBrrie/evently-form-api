package org.example.submission;

import org.example.validator.FieldValidationError;
import org.example.form.Form;
import org.example.validator.FormFieldValidator;
import org.example.form.FormRepository;
import org.example.form.exception.FormNotFoundException;
import org.example.submission.dto.SubmissionRequestDto;
import org.example.submission.dto.SubmissionResponseDto;
import org.example.submission.exception.FormClosedException;
import org.example.submission.exception.InvalidSubmissionException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class SubmissionService {

    private final SubmissionRepository submissionRepository;
    private final FormRepository formRepository;
    private final FormFieldValidator validator;

    public SubmissionService(SubmissionRepository submissionRepository, FormRepository formRepository,
                             FormFieldValidator validator) {
        this.submissionRepository = submissionRepository;
        this.formRepository = formRepository;
        this.validator = validator;
    }

    @Transactional
    public SubmissionResponseDto create(UUID eventId, SubmissionRequestDto request) {
        Form form = formRepository.findByEventId(eventId)
                .orElseThrow(() -> FormNotFoundException.forEvent(eventId));
        if (!form.isOpen(Instant.now())) {
            throw new FormClosedException(eventId);
        }
        List<FieldValidationError> errors = validator.validate(form, request.answers());
        if (!errors.isEmpty()) {
            throw new InvalidSubmissionException(errors);
        }
        Submission submission = new Submission(form, validator.normalize(form, request.answers()));
        return SubmissionResponseDto.from(submissionRepository.save(submission));
    }

    @Transactional(readOnly = true)
    public List<SubmissionResponseDto> findByEventId(UUID eventId) {
        Form form = formRepository.findByEventId(eventId)
                .orElseThrow(() -> FormNotFoundException.forEvent(eventId));
        return submissionRepository.findByFormOrderBySubmittedAtAsc(form).stream()
                .map(SubmissionResponseDto::from)
                .toList();
    }
}
