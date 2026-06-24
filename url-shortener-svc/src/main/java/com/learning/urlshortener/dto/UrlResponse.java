package com.learning.urlshortener.dto;

import com.learning.urlshortener.model.ShortUrl;

import java.time.Instant;

/**
 * API response describing a short URL and its statistics.
 */
public record UrlResponse(
        String shortCode,
        String shortLink,
        String originalUrl,
        long clickCount,
        Instant createdAt,
        Instant expiresAt
) {
    public static UrlResponse from(ShortUrl item, String shortLink) {
        return new UrlResponse(
                item.getShortCode(),
                shortLink,
                item.getOriginalUrl(),
                item.getClickCount(),
                item.getCreatedAt(),
                item.getExpiresAt()
        );
    }
}
