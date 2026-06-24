package com.learning.urlshortener.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Request body for creating a short URL.
 *
 * @param url     the long URL to shorten (must be http/https)
 * @param ttlDays optional time-to-live in days (0 = never expires; null = use server default)
 */
public record CreateUrlRequest(
        @NotBlank(message = "url must not be blank")
        @Pattern(regexp = "^https?://.+", message = "url must start with http:// or https://")
        String url,

        @Min(value = 0, message = "ttlDays must be 0 or greater")
        Integer ttlDays
) {
}
