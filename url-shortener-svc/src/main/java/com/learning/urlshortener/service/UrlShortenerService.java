package com.learning.urlshortener.service;

import com.learning.urlshortener.config.ShortUrlProperties;
import com.learning.urlshortener.exception.CodeGenerationException;
import com.learning.urlshortener.exception.ShortUrlNotFoundException;
import com.learning.urlshortener.model.ShortUrl;
import com.learning.urlshortener.repository.ShortUrlRepository;
import com.learning.urlshortener.repository.UrlCache;
import com.learning.urlshortener.util.Constants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;

/**
 * Orchestrates the URL shortening use cases over a PostgreSQL + Redis combination:
 * PostgreSQL is the durable source of truth (dedup via an indexed hash, collision-safe
 * inserts, atomic click counter), and Redis is a cache-aside layer for the redirect hot path.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UrlShortenerService {

    private final ShortUrlRepository repository;
    private final UrlCache cache;
    private final ShortCodeGenerator codeGenerator;
    private final ShortUrlProperties properties;

    /**
     * Creates (or reuses) a short link for the given URL.
     *
     * @param originalUrl the long URL to shorten
     * @param ttlDays     optional override for time-to-live in days (null = config default, 0 = never)
     */
    @Transactional
    public ShortUrl createShortUrl(String originalUrl, Integer ttlDays) {
        String hash = sha256(originalUrl);

        // Deduplicate: if we already have a (non-expired) short link for this URL, reuse it.
        Optional<ShortUrl> existing = repository.findByOriginalUrlHash(hash)
                .filter(item -> !item.isExpired());
        if (existing.isPresent()) {
            log.debug("Reusing existing short code '{}' for URL", existing.get().getShortCode());
            return existing.get();
        }

        Instant now = Instant.now();
        int effectiveTtlDays = ttlDays != null ? ttlDays : properties.getDefaultTtlDays();
        Instant expiresAt = effectiveTtlDays > 0
                ? now.plusSeconds(effectiveTtlDays * Constants.Time.SECONDS_PER_DAY)
                : null;

        int maxAttempts = properties.getMaxGenerationAttempts();
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            ShortUrl item = new ShortUrl();
            item.setShortCode(codeGenerator.generate());
            item.setOriginalUrl(originalUrl);
            item.setOriginalUrlHash(hash);
            item.setCreatedAt(now);
            item.setExpiresAt(expiresAt);
            item.setClickCount(0L);

            try {
                ShortUrl saved = repository.saveAndFlush(item);
                log.info("Created short code '{}'", saved.getShortCode());
                return saved;
            } catch (DataIntegrityViolationException e) {
                // Primary-key collision on the random short code - retry with a new code.
                log.debug("Collision on attempt {}/{}, retrying", attempt, maxAttempts);
            }
        }
        throw new CodeGenerationException(maxAttempts);
    }

    /**
     * Resolves a short code to its original URL and atomically increments the click count.
     * Reads go through Redis first (cache-aside) to keep redirects fast.
     */
    @Transactional
    public String resolveAndCount(String shortCode) {
        Optional<String> cached = cache.getOriginalUrl(shortCode);
        if (cached.isPresent()) {
            if (repository.incrementClickCount(shortCode) == 0) {
                // Cache is stale (row gone) - drop it and fall through to the DB lookup.
                cache.evict(shortCode);
            } else {
                return cached.get();
            }
        }

        ShortUrl item = repository.findById(shortCode)
                .filter(url -> !url.isExpired())
                .orElseThrow(() -> new ShortUrlNotFoundException(shortCode));

        repository.incrementClickCount(shortCode);
        cache.put(shortCode, item.getOriginalUrl(), cacheTtlSeconds(item));
        return item.getOriginalUrl();
    }

    @Transactional(readOnly = true)
    public ShortUrl getStats(String shortCode) {
        return repository.findById(shortCode)
                .filter(url -> !url.isExpired())
                .orElseThrow(() -> new ShortUrlNotFoundException(shortCode));
    }

    @Transactional(readOnly = true)
    public List<ShortUrl> list(int limit) {
        return repository.findAllOrdered(Limit.of(limit));
    }

    @Transactional
    public void delete(String shortCode) {
        if (!repository.existsById(shortCode)) {
            throw new ShortUrlNotFoundException(shortCode);
        }
        repository.deleteById(shortCode);
        cache.evict(shortCode);
    }

    public String buildShortLink(String shortCode) {
        return properties.getBaseUrl() + "/" + shortCode;
    }

    private static long cacheTtlSeconds(ShortUrl item) {
        if (item.getExpiresAt() == null) {
            return Constants.Cache.DEFAULT_TTL_SECONDS;
        }
        long remaining = item.getExpiresAt().getEpochSecond() - Instant.now().getEpochSecond();
        return Math.min(remaining, Constants.Cache.DEFAULT_TTL_SECONDS);
    }

    private static String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance(Constants.Hash.SHA_256);
            byte[] bytes = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}
