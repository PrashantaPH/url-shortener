package com.learning.urlshortener.controller;

import com.learning.urlshortener.service.UrlShortenerService;
import com.learning.urlshortener.util.Constants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequiredArgsConstructor
@Tag(name = "Redirect", description = "Public short-link redirection")
public class RedirectController {

    private final UrlShortenerService service;

    /**
     * Resolves a short code and issues a 302 redirect to the original URL.
     * The click counter is incremented atomically as part of resolution.
     */
    @GetMapping("/{code:" + Constants.ShortCode.PATH_REGEX + "}")
    @Operation(summary = "Redirect a short code to its original URL")
    public ResponseEntity<Void> redirect(@PathVariable String code) {
        String originalUrl = service.resolveAndCount(code);
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(originalUrl))
                .build();
    }
}
