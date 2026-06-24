package com.learning.urlshortener;

import com.learning.urlshortener.dto.CreateUrlRequest;
import com.learning.urlshortener.dto.UrlResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.net.HttpURLConnection;
import java.net.URI;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * End-to-end test against a running PostgreSQL (source of truth) and Redis (cache).
 *
 * <p>Start PostgreSQL and Redis (see README) with the connection details in .env before
 * running this test.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class UrlShortenerIntegrationTest {

    @LocalServerPort
    int port;

    @Autowired
    TestRestTemplate rest;

    @Test
    void createsResolvesAndCountsClicks() {
        // create
        ResponseEntity<UrlResponse> created = rest.postForEntity(
                base() + "/api/v1/urls",
                new CreateUrlRequest("https://example.com/some/long/path", 1),
                UrlResponse.class);
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        String code = created.getBody().shortCode();
        assertThat(code).hasSize(7);

        // dedup: same URL returns the same code
        ResponseEntity<UrlResponse> again = rest.postForEntity(
                base() + "/api/v1/urls",
                new CreateUrlRequest("https://example.com/some/long/path", 1),
                UrlResponse.class);
        assertThat(again.getBody().shortCode()).isEqualTo(code);

        // redirect twice (atomic counter)
        followWithoutRedirect(base() + "/" + code);
        followWithoutRedirect(base() + "/" + code);

        // stats reflect the click count
        ResponseEntity<UrlResponse> stats = rest.getForEntity(
                base() + "/api/v1/urls/" + code, UrlResponse.class);
        assertThat(stats.getBody().clickCount()).isEqualTo(2L);
        assertThat(stats.getBody().originalUrl()).isEqualTo("https://example.com/some/long/path");
    }

    @Test
    void rejectsInvalidUrl() {
        ResponseEntity<String> response = rest.postForEntity(
                base() + "/api/v1/urls",
                new CreateUrlRequest("not-a-url", null),
                String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    private String base() {
        return "http://localhost:" + port;
    }

    private void followWithoutRedirect(String url) {
        try {
            HttpURLConnection conn = (HttpURLConnection) URI.create(url).toURL().openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setRequestMethod("GET");
            conn.getResponseCode();
            conn.disconnect();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
