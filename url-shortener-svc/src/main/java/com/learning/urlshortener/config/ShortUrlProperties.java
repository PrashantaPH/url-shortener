package com.learning.urlshortener.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Strongly-typed binding for the {@code app.short-url.*} settings in application.yml.
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "app.short-url")
public class ShortUrlProperties {

    private String baseUrl = "http://localhost:8080";
    private int defaultTtlDays = 30;
    private int maxGenerationAttempts = 5;
}
