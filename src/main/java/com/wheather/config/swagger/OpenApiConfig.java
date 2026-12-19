package com.wheather.config.swagger;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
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
                    .info(new Info().title("GScience wheather Microservice")
                            .version("2.0")
                            .description("""
                                    API documentation for the Spring Boot wheather aplication.
                                    Specifications:
                                    java version: java 25
                                    """))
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
