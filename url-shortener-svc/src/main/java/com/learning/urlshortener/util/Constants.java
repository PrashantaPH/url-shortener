package com.learning.urlshortener.util;

/**
 * Central place for reusable constant values shared across the application.
 *
 * <p>Grouped into nested classes by concern so call sites read clearly, e.g.
 * {@code Constants.Db.CLICK_COUNT} or {@code Constants.ShortCode.LENGTH}. Keeping these
 * here avoids "magic strings/numbers" drifting out of sync between the model, repository,
 * table initializer and controllers.
 */
public final class Constants {

    private Constants() {
    }

    /** Database table/index/column names. Must match the JPA mappings on {@code ShortUrl}. */
    public static final class Db {
        public static final String TABLE_NAME = "short_urls";
        public static final String ORIGINAL_URL_HASH_INDEX = "idx_original_url_hash";

        public static final String SHORT_CODE = "short_code";
        public static final String ORIGINAL_URL = "original_url";
        public static final String ORIGINAL_URL_HASH = "original_url_hash";
        public static final String CREATED_AT = "created_at";
        public static final String EXPIRES_AT = "expires_at";
        public static final String CLICK_COUNT = "click_count";

        private Db() {
        }
    }

    /** Redis cache keys / settings for the redirect hot path. */
    public static final class Cache {
        /** Key prefix for the shortCode -> originalUrl cache entries. */
        public static final String URL_KEY_PREFIX = "url:";
        /** Default cache TTL in seconds when a link has no (or a long) expiry. */
        public static final long DEFAULT_TTL_SECONDS = 3_600L;

        private Cache() {
        }
    }

    /** Short-code generation rules. */
    public static final class ShortCode {
        public static final String ALPHABET =
                "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
        public static final int LENGTH = 7;
        /** Spring path-variable regex that matches a valid short code. */
        public static final String PATH_REGEX = "[0-9a-zA-Z]{" + LENGTH + "}";

        private ShortCode() {
        }
    }

    /** Time-related constants. */
    public static final class Time {
        public static final long SECONDS_PER_DAY = 86_400L;

        private Time() {
        }
    }

    /** Hashing / security. */
    public static final class Hash {
        public static final String SHA_256 = "SHA-256";

        private Hash() {
        }
    }

    /** SLF4J MDC keys (populated by the logging aspect, referenced by logback patterns). */
    public static final class Mdc {
        public static final String REQUEST_ID = "requestId";
        public static final String METHOD = "method";

        private Mdc() {
        }
    }
}
