package org.example.form;

import org.example.event.Event;
import org.example.event.EventRepository;
import org.example.form.dto.CreateFormRequestDto;
import org.example.form.dto.FormResponseDto;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
public class FormService {

    private final FormRepository formRepository;
    private final EventRepository eventRepository;
    private final FormDirector formDirector;

    public FormService(FormRepository formRepository, EventRepository eventRepository, FormDirector formDirector) {
        this.formRepository = formRepository;
        this.eventRepository = eventRepository;
        this.formDirector = formDirector;
    }

    /** Creates the event's form from the template for its event type. An event has at most one form. */
    @Transactional
    public FormResponseDto create(UUID eventId, CreateFormRequestDto request) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Event with id " + eventId + " not found"));
        if (formRepository.existsByEventId(eventId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Event with id " + eventId + " already has a form");
        }
        Form form = formDirector.build(event, request.title(), request.closesAt().toInstant());
        return FormResponseDto.from(formRepository.save(form));
    }

    // Mapping happens inside the transaction, because the fields are loaded lazily.
    @Transactional(readOnly = true)
    public FormResponseDto findByEventId(UUID eventId) {
        return formRepository.findByEventId(eventId)
                .map(FormResponseDto::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Form for event with id " + eventId + " not found"));
    }
}
