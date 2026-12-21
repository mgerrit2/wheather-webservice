package com.wheather.config.swagger;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.util.List;


@Configuration
public class OpenApiConfig {

    @Primary
    @Bean
    public OpenAPI customOpenAPI(){
            return new OpenAPI()
                    .info(new Info()
                            .title("GScience Wheather Microservice")
                            .version("2.0")
                            .description("""
                                API documentation for the Spring Boot weather application.
                                - **WBGT** WBGT Safety Calculator                        
                                - **Wheather:** Wheather data info
                                - **Municipality validation:** Accepts Unicode letters, combining marks, spaces, dots, hyphens, and straight/curly apostrophes (enforced server-side via `@ValidCity`).
                                - **Error format:** RFC 9457 / Spring `ProblemDetail` JSON for client and upstream errors.
                                - **Runtime:** Java 25
                                """)
                            .contact(new Contact()
                                    .name("GScience Engineering")
                                    .email("gerrits.marc@hotmail.com"))
                            .license(new License()
                                    .name("Proprietary")))
                    .servers(List.of(
                            new io.swagger.v3.oas.models.servers.Server()
                                    .url("http://localhost:8080")
                                    .description("localhost"),
                            new io.swagger.v3.oas.models.servers.Server()
                                    .url("https://wheather-webservice.onrender.com")
                                    .description("Render service")

                    ));
    }
    @Bean
    public GroupedOpenApi publicApi() {
        OpenApiCustomizer additionalPropsFalse = openApi -> {
            Components components = openApi.getComponents();
            if (components != null && components.getSchemas() != null) {
                // Stream directly from the map values to avoid variable assignment errors
                components.getSchemas().values().forEach(schema -> {
                    if (schema != null && schema.getAdditionalProperties() == null) {
                        schema.setAdditionalProperties(false);
                    }
                });
            }
        };

        return GroupedOpenApi.builder()
                .group("public")
                .pathsToMatch("/**")
                .addOpenApiCustomizer(additionalPropsFalse)
                .build();
    }

}
