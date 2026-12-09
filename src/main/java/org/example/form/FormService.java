package org.example.form;

import org.example.event.Event;
import org.example.event.EventRepository;
import org.example.event.exception.EventNotFoundException;
import org.example.form.dto.CreateFormRequestDto;
import org.example.form.dto.FormResponseDto;
import org.example.form.exception.FormAlreadyExistsException;
import org.example.form.exception.FormNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
                .orElseThrow(() -> new EventNotFoundException(eventId));
        if (formRepository.existsByEventId(eventId)) {
            throw new FormAlreadyExistsException(eventId);
        }
        Form form = formDirector.build(event, request.title(), request.closesAt().toInstant());
        return FormResponseDto.from(formRepository.save(form));
    }

    // Mapping happens inside the transaction, because the fields are loaded lazily.
    @Transactional(readOnly = true)
    public FormResponseDto findByEventId(UUID eventId) {
        return formRepository.findByEventId(eventId)
                .map(FormResponseDto::from)
                .orElseThrow(() -> FormNotFoundException.forEvent(eventId));
    }
}
