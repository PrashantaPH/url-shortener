package com.learning.urlshortener.controller;

import com.learning.urlshortener.dto.CreateUrlRequest;
import com.learning.urlshortener.dto.UrlResponse;
import com.learning.urlshortener.model.ShortUrl;
import com.learning.urlshortener.service.UrlShortenerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/urls")
@RequiredArgsConstructor
@Tag(name = "URL Management", description = "Create, inspect and delete short URLs")
public class UrlController {

    private final UrlShortenerService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create (or reuse) a short URL for a long URL")
    public UrlResponse create(@Valid @RequestBody CreateUrlRequest request) {
        ShortUrl item = service.createShortUrl(request.url(), request.ttlDays());
        return UrlResponse.from(item, service.buildShortLink(item.getShortCode()));
    }

    @GetMapping("/{code}")
    @Operation(summary = "Get statistics for a short URL")
    public UrlResponse stats(@PathVariable String code) {
        ShortUrl item = service.getStats(code);
        return UrlResponse.from(item, service.buildShortLink(item.getShortCode()));
    }

    @GetMapping
    @Operation(summary = "List short URLs (admin helper; uses a table scan)")
    public List<UrlResponse> list(@RequestParam(defaultValue = "50") int limit) {
        return service.list(limit).stream()
                .map(item -> UrlResponse.from(item, service.buildShortLink(item.getShortCode())))
                .toList();
    }

    @DeleteMapping("/{code}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a short URL")
    public ResponseEntity<Void> delete(@PathVariable String code) {
        service.delete(code);
        return ResponseEntity.noContent().build();
    }
}
