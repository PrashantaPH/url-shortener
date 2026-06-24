package com.learning.urlshortener.exception;

/**
 * Thrown when a short code cannot be resolved (unknown or expired).
 */
public class ShortUrlNotFoundException extends RuntimeException {
    public ShortUrlNotFoundException(String shortCode) {
        super("No active short URL found for code '" + shortCode + "'");
    }
}
