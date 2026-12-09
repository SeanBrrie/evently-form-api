package org.example.common;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Runs the whole app on an in-memory H2 database, so no Postgres is needed.
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:apidocs",
        "spring.datasource.username=sa",
        "spring.datasource.password="
})
@AutoConfigureMockMvc
class OpenApiDocsTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void documentsEveryControllerEndpoint() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Evently form API"))
                .andExpect(jsonPath("$.paths['/api/events'].post").exists())
                .andExpect(jsonPath("$.paths['/api/events'].get").exists())
                .andExpect(jsonPath("$.paths['/api/events/{id}'].get").exists())
                .andExpect(jsonPath("$.paths['/api/events/{id}'].put").exists())
                .andExpect(jsonPath("$.paths['/api/events/{id}'].delete").exists())
                .andExpect(jsonPath("$.paths['/api/events/{eventId}/form'].post").exists())
                .andExpect(jsonPath("$.paths['/api/events/{eventId}/form'].get").exists())
                .andExpect(jsonPath("$.paths['/api/events/{eventId}/form/submissions'].post").exists())
                .andExpect(jsonPath("$.paths['/api/events/{eventId}/form/submissions'].get").exists());
    }

    @Test
    void servesSwaggerUi() throws Exception {
        mockMvc.perform(get("/swagger-ui.html"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", containsString("/swagger-ui/index.html")));
    }
}
