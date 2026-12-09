package org.example.common;

import org.example.event.Event;
import org.example.event.EventRepository;
import org.example.event.EventType;
import org.example.form.FormBuilder;
import org.example.form.FormRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Runs the whole app on an in-memory H2 database, so no Postgres is needed.
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:exceptions",
        "spring.datasource.username=sa",
        "spring.datasource.password="
})
@AutoConfigureMockMvc
class ApiExceptionHandlerTest {

    private static final String FORM_JSON = """
            {"title": "Sign-up", "closesAt": "2999-01-01T00:00:00Z"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private FormRepository formRepository;

    @Test
    void unknownEventIsNotFound() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(get("/api/events/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Event with id " + id + " not found"));

        mockMvc.perform(put("/api/events/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "x", "startsAt": "2999-01-01T00:00:00Z", "type": "MEETUP"}
                                """))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/events/{eventId}/form", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(FORM_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Event with id " + id + " not found"));
    }

    @Test
    void eventWithoutFormHasNoFormToReadOrSubmitTo() throws Exception {
        UUID eventId = saveEvent().getId();

        mockMvc.perform(get("/api/events/{eventId}/form", eventId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Form for event with id " + eventId + " not found"));

        mockMvc.perform(post("/api/events/{eventId}/form/submissions", eventId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"answers\": {}}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Form for event with id " + eventId + " not found"));
    }

    @Test
    void secondFormForAnEventIsAConflict() throws Exception {
        UUID eventId = saveEvent().getId();

        mockMvc.perform(post("/api/events/{eventId}/form", eventId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(FORM_JSON))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/events/{eventId}/form", eventId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(FORM_JSON))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Event with id " + eventId + " already has a form"));
    }

    @Test
    void submittingToAClosedFormIsAConflict() throws Exception {
        Event event = saveEvent();
        // The API refuses a closesAt in the past, so save an already closed form directly.
        formRepository.save(new FormBuilder(event, "Sign-up", Instant.now().minusSeconds(60))
                .addTextField("name", "Naam", true)
                .build());

        mockMvc.perform(post("/api/events/{eventId}/form/submissions", event.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"answers\": {\"name\": \"Sean\"}}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Form for event with id " + event.getId() + " is closed"));
    }

    private Event saveEvent() {
        return eventRepository.save(new Event("Meetup", null, OffsetDateTime.now().plusDays(7), EventType.MEETUP));
    }
}
