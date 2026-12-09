package org.example.form;

import jakarta.validation.Valid;
import org.example.form.dto.CreateFormRequestDto;
import org.example.form.dto.FormResponseDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.UUID;

@RestController
@RequestMapping("/api/events/{eventId}/form")
public class FormController {

    private final FormService formService;

    public FormController(FormService formService) {
        this.formService = formService;
    }

    @PostMapping
    public ResponseEntity<FormResponseDto> create(@PathVariable UUID eventId, @Valid @RequestBody CreateFormRequestDto request) {
        FormResponseDto created = formService.create(eventId, request);
        // The form lives at the same URL it was posted to (one form per event).
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequestUri().build().toUri())
                .body(created);
    }

    @GetMapping
    public FormResponseDto findByEventId(@PathVariable UUID eventId) {
        return formService.findByEventId(eventId);
    }
}
