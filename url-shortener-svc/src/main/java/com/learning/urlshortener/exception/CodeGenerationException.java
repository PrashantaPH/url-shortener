package com.learning.urlshortener.exception;

/**
 * Thrown when a unique short code could not be generated after several attempts.
 */
public class CodeGenerationException extends RuntimeException {
    public CodeGenerationException(int attempts) {
        super("Failed to generate a unique short code after " + attempts + " attempts");
    }
}
