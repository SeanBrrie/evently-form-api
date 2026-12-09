package org.example.event;

import org.example.event.dto.EventRequestDto;
import org.example.event.dto.EventResponseDto;
import org.example.form.FormRepository;
import org.example.submission.SubmissionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final FormRepository formRepository;
    private final SubmissionRepository submissionRepository;

    public EventService(EventRepository eventRepository, FormRepository formRepository,
                        SubmissionRepository submissionRepository) {
        this.eventRepository = eventRepository;
        this.formRepository = formRepository;
        this.submissionRepository = submissionRepository;
    }

    @Transactional
    public EventResponseDto create(EventRequestDto request) {
        Event event = new Event(request.title(), request.description(), request.startsAt(), request.type());
        return EventResponseDto.from(eventRepository.save(event));
    }

    @Transactional(readOnly = true)
    public List<EventResponseDto> findAll() {
        return eventRepository.findAll().stream()
                .map(EventResponseDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public EventResponseDto findById(UUID id) {
        return EventResponseDto.from(getEvent(id));
    }

    @Transactional
    public EventResponseDto update(UUID id, EventRequestDto request) {
        Event event = getEvent(id);
        event.update(request.title(), request.description(), request.startsAt(), request.type());
        return EventResponseDto.from(event);
    }

    @Transactional
    public void delete(UUID id) {
        Event event = getEvent(id);
        // Submissions reference the form and the form references the event, so delete bottom-up.
        formRepository.findByEventId(id).ifPresent(form -> {
            submissionRepository.deleteByForm(form);
            formRepository.delete(form);
        });
        eventRepository.delete(event);
    }

    private Event getEvent(UUID id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event with id " + id + " not found"));
    }
}
