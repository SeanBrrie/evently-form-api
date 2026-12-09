package org.example.event;

import org.example.event.dto.EventRequest;
import org.example.event.dto.EventResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class EventService {

    private final EventRepository eventRepository;

    public EventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @Transactional
    public EventResponse create(EventRequest request) {
        Event event = new Event(request.title(), request.description(), request.startsAt());
        return EventResponse.from(eventRepository.save(event));
    }

    @Transactional(readOnly = true)
    public List<EventResponse> findAll() {
        return eventRepository.findAll().stream()
                .map(EventResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public EventResponse findById(UUID id) {
        return EventResponse.from(getEvent(id));
    }

    @Transactional
    public EventResponse update(UUID id, EventRequest request) {
        Event event = getEvent(id);
        // No save() needed: the entity is managed, so changes are flushed when the transaction commits.
        event.update(request.title(), request.description(), request.startsAt());
        return EventResponse.from(event);
    }

    @Transactional
    public void delete(UUID id) {
        eventRepository.delete(getEvent(id));
    }

    private Event getEvent(UUID id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event with id " + id + " not found"));
    }
}
