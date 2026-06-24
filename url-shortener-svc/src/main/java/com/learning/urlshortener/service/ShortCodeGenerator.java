package com.learning.urlshortener.service;

import com.learning.urlshortener.util.Constants;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;

/**
 * Generates random Base62 short codes. Random (rather than sequential) codes are
 * intentionally used so the project demonstrates collision-safe inserts
 * (primary-key uniqueness) with retry-on-collision.
 */
@Component
public class ShortCodeGenerator {

    private final SecureRandom random = new SecureRandom();

    public String generate() {
        StringBuilder sb = new StringBuilder(Constants.ShortCode.LENGTH);
        for (int i = 0; i < Constants.ShortCode.LENGTH; i++) {
            sb.append(Constants.ShortCode.ALPHABET.charAt(random.nextInt(Constants.ShortCode.ALPHABET.length())));
        }
        return sb.toString();
    }
}
