package com.kajal.URL.ShortnerAPI.controller;

import com.kajal.URL.ShortnerAPI.dto.ShortenRequest;
import com.kajal.URL.ShortnerAPI.dto.ShortenResponse;
import com.kajal.URL.ShortnerAPI.dto.StatsResponse;
import com.kajal.URL.ShortnerAPI.service.UrlService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class UrlController {

    private final UrlService urlService;

    @PostMapping("/api/urls")
    public ResponseEntity<ShortenResponse> shorten(@Valid @RequestBody ShortenRequest request,
            Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.status(HttpStatus.CREATED).body(urlService.shorten(request, email));
    }

    @GetMapping("/api/urls")
    public ResponseEntity<List<StatsResponse>> myUrls(Authentication authentication) {
        return ResponseEntity.ok(urlService.getMyUrls(authentication.getName()));
    }

    @GetMapping("/api/urls/{shortCode}/stats")
    public ResponseEntity<StatsResponse> stats(@PathVariable String shortCode,
            Authentication authentication) {
        return ResponseEntity.ok(urlService.getStats(shortCode, authentication.getName()));
    }

    @DeleteMapping("/api/urls/{shortCode}")
    public ResponseEntity<Void> delete(@PathVariable String shortCode,
            Authentication authentication) {
        urlService.deleteUrl(shortCode, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{shortCode}")
    public ResponseEntity<Void> redirect(@PathVariable String shortCode) {
        String longUrl = urlService.getOriginalUrl(shortCode);
        return ResponseEntity.status(HttpStatus.FOUND).location(URI.create(longUrl)).build();
    }
}