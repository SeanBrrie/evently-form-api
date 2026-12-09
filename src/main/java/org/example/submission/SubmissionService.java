package org.example.submission;

import org.example.form.Form;
import org.example.form.FormRepository;
import org.example.submission.dto.SubmissionRequest;
import org.example.submission.dto.SubmissionResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Service
public class SubmissionService {

    private final SubmissionRepository submissionRepository;
    private final FormRepository formRepository;
    private final SubmissionValidator validator;

    public SubmissionService(SubmissionRepository submissionRepository, FormRepository formRepository,
                             SubmissionValidator validator) {
        this.submissionRepository = submissionRepository;
        this.formRepository = formRepository;
        this.validator = validator;
    }

    /** Stores the answers for the event's form, after checking them against the form's fields. */
    @Transactional
    public SubmissionResponse create(UUID eventId, SubmissionRequest request) {
        Form form = formRepository.findByEventId(eventId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Form for event with id " + eventId + " not found"));
        if (!form.isOpen(Instant.now())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Form for event with id " + eventId + " is closed");
        }
        Map<String, String> answers = validator.validate(form, request.answers());
        return SubmissionResponse.from(submissionRepository.save(new Submission(form, answers)));
    }
}
