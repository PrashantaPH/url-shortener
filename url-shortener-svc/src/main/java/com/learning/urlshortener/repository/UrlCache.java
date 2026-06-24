package com.learning.urlshortener.repository;

import com.learning.urlshortener.util.Constants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import java.net.http.HttpClient;
import java.security.cert.X509Certificate;
import java.util.List;
import java.util.Optional;

/**
 * Cache-aside helper for the redirect hot path, backed by the <strong>Upstash Redis REST
 * API</strong> over HTTPS (port 443).
 *
 * <p>Why REST instead of a normal Redis client? The RESP/TCP protocol uses port 6379, which
 * is blocked on many corporate networks. Upstash exposes the same database over an HTTPS REST
 * endpoint on 443, which firewalls typically allow - so this works on a locked-down office
 * laptop with nothing to install.
 *
 * <p>Resolving a short code happens on every redirect, so we cache the
 * {@code shortCode -> originalUrl} mapping to avoid hitting PostgreSQL on each click.
 * PostgreSQL remains the source of truth; the cache is best-effort and safe to lose. If the
 * REST URL/token are not configured, caching is silently disabled.
 *
 * <p><strong>insecure-tls:</strong> On networks with a TLS-intercepting proxy the JVM may
 * reject the proxy's re-signed certificate (PKIX path building failed). Setting
 * {@code app.cache.upstash.insecure-tls=true} disables certificate validation for these REST
 * calls only. This is a development convenience for trusted corporate networks and must NOT
 * be enabled in production.
 */
@Slf4j
@Component
public class UrlCache {

    /** Shape of an Upstash REST response: {@code {"result": ...}} or {@code {"error": "..."}}. */
    private record UpstashResponse(Object result, String error) {
    }

    private final RestClient client;
    private final boolean enabled;

    public UrlCache(@Value("${app.cache.upstash.rest-url:}") String restUrl,
                    @Value("${app.cache.upstash.rest-token:}") String restToken,
                    @Value("${app.cache.upstash.insecure-tls:false}") boolean insecureTls) {
        this.enabled = StringUtils.hasText(restUrl) && StringUtils.hasText(restToken);
        this.client = enabled ? buildClient(restUrl, restToken, insecureTls) : null;
        if (!enabled) {
            log.info("Upstash REST cache not configured - running without a cache layer");
        } else if (insecureTls) {
            log.warn("Upstash REST cache is using INSECURE TLS (certificate validation "
                    + "disabled) - do not enable this in production");
        }
    }

    private static RestClient buildClient(String restUrl, String restToken, boolean insecureTls) {
        RestClient.Builder builder = RestClient.builder()
                .baseUrl(restUrl)
                .defaultHeader("Authorization", "Bearer " + restToken);
        if (insecureTls) {
            HttpClient httpClient = HttpClient.newBuilder()
                    .sslContext(trustAllSslContext())
                    .build();
            builder.requestFactory(new JdkClientHttpRequestFactory(httpClient));
        }
        return builder.build();
    }

    /** Builds an SSLContext that trusts any certificate. Use only on trusted networks. */
    private static SSLContext trustAllSslContext() {
        TrustManager[] trustAll = {
                new X509TrustManager() {
                    @Override
                    public void checkClientTrusted(X509Certificate[] chain, String authType) {
                    }

                    @Override
                    public void checkServerTrusted(X509Certificate[] chain, String authType) {
                    }

                    @Override
                    public X509Certificate[] getAcceptedIssuers() {
                        return new X509Certificate[0];
                    }
                }
        };
        try {
            SSLContext context = SSLContext.getInstance("TLS");
            context.init(null, trustAll, new java.security.SecureRandom());
            return context;
        } catch (Exception e) {
            throw new IllegalStateException("Failed to build insecure SSL context", e);
        }
    }

    public Optional<String> getOriginalUrl(String shortCode) {
        if (!enabled) {
            return Optional.empty();
        }
        try {
            UpstashResponse response = command(List.of("GET", key(shortCode)));
            Object result = response == null ? null : response.result();
            return Optional.ofNullable(result).map(Object::toString);
        } catch (RuntimeException e) {
            log.warn("Cache read failed for '{}': {}", shortCode, e.getMessage());
            return Optional.empty();
        }
    }

    public void put(String shortCode, String originalUrl, long ttlSeconds) {
        if (!enabled) {
            return;
        }
        try {
            long effectiveTtl = ttlSeconds > 0 ? ttlSeconds : Constants.Cache.DEFAULT_TTL_SECONDS;
            command(List.of("SET", key(shortCode), originalUrl, "EX", String.valueOf(effectiveTtl)));
        } catch (RuntimeException e) {
            log.warn("Cache write failed for '{}': {}", shortCode, e.getMessage());
        }
    }

    public void evict(String shortCode) {
        if (!enabled) {
            return;
        }
        try {
            command(List.of("DEL", key(shortCode)));
        } catch (RuntimeException e) {
            log.warn("Cache evict failed for '{}': {}", shortCode, e.getMessage());
        }
    }

    /** Sends a single Redis command as a JSON array to the Upstash REST endpoint. */
    private UpstashResponse command(List<String> args) {
        return client.post()
                .uri("")
                .contentType(MediaType.APPLICATION_JSON)
                .body(args)
                .retrieve()
                .body(UpstashResponse.class);
    }

    private static String key(String shortCode) {
        return Constants.Cache.URL_KEY_PREFIX + shortCode;
    }
}
