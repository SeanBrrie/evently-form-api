package org.example.submission;

import jakarta.validation.Valid;
import org.example.submission.dto.SubmissionRequestDto;
import org.example.submission.dto.SubmissionResponseDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/events/{eventId}/form/submissions")
public class SubmissionController {

    private final SubmissionService submissionService;

    public SubmissionController(SubmissionService submissionService) {
        this.submissionService = submissionService;
    }

    @PostMapping
    public ResponseEntity<SubmissionResponseDto> create(@PathVariable UUID eventId,
                                                        @Valid @RequestBody SubmissionRequestDto request) {
        SubmissionResponseDto created = submissionService.create(eventId, request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    public List<SubmissionResponseDto> findByEventId(@PathVariable UUID eventId) {
        return submissionService.findByEventId(eventId);
    }
}
