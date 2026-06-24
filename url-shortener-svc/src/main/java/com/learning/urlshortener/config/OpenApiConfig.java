package com.learning.urlshortener.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(info = @Info(
        title = "URL Shortener",
        version = "v1",
        description = "A learning project demonstrating a PostgreSQL + Redis combination with "
                + "Spring Boot: JPA persistence, indexed deduplication, atomic click counters "
                + "and Redis cache-aside redirects."))
public class OpenApiConfig {
}
