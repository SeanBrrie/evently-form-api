package org.example.submission;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.jayway.jsonpath.JsonPath;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Runs the whole app on an in-memory H2 database, so no Postgres is needed.
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:submissions",
        "spring.datasource.username=sa",
        "spring.datasource.password="
})
@AutoConfigureMockMvc
class SubmissionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void listsTheFormsSubmissionsOldestFirstWithNormalizedAnswers() throws Exception {
        String eventId = createBorrel();
        String formId = createForm(eventId);
        submit(eventId, "{\"answers\": {\"name\": \"Ada\", \"email\": \"ada@example.com\", \"dateOfBirth\": \" 1990-05-01 \"}}");
        submit(eventId, "{\"answers\": {\"name\": \"Grace\", \"email\": \"grace@example.com\", \"dateOfBirth\": \"1985-12-09\", \"guests\": \"2.0\"}}");

        mockMvc.perform(get("/api/events/{eventId}/form/submissions", eventId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].formId").value(formId))
                .andExpect(jsonPath("$[0].answers.name").value("Ada"))
                .andExpect(jsonPath("$[0].answers.dateOfBirth").value("1990-05-01"))
                .andExpect(jsonPath("$[1].answers.name").value("Grace"))
                .andExpect(jsonPath("$[1].answers.guests").value("2"));
    }

    @Test
    void formWithoutSubmissionsReturnsAnEmptyList() throws Exception {
        String eventId = createBorrel();
        createForm(eventId);

        mockMvc.perform(get("/api/events/{eventId}/form/submissions", eventId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void eventWithoutFormIsNotFound() throws Exception {
        String eventId = createBorrel();

        mockMvc.perform(get("/api/events/{eventId}/form/submissions", eventId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Form for event with id " + eventId + " not found"));
    }

    private String createBorrel() throws Exception {
        String response = mockMvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "Vrijdagborrel", "startsAt": "2999-01-15T17:00:00+01:00", "type": "BORREL"}
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(response, "$.id");
    }

    private String createForm(String eventId) throws Exception {
        String response = mockMvc.perform(post("/api/events/{eventId}/form", eventId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "Aanmelden", "closesAt": "2999-01-14T23:59:00+01:00"}
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(response, "$.id");
    }

    private void submit(String eventId, String body) throws Exception {
        mockMvc.perform(post("/api/events/{eventId}/form/submissions", eventId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());
    }
}
