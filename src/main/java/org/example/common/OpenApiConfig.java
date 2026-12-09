package org.example.common;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Title and description for the generated API docs. springdoc finds the endpoints itself:
 * Swagger UI is at /swagger-ui.html and the OpenAPI JSON at /v3/api-docs.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI eventlyOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Evently form API")
                .description("Events, their registration forms and form submissions.")
                .version("1.0"));
    }
}
