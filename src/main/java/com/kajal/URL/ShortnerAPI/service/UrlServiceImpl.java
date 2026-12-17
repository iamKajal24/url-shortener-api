package com.kajal.URL.ShortnerAPI.service;

import com.kajal.URL.ShortnerAPI.dto.ShortenRequest;
import com.kajal.URL.ShortnerAPI.dto.ShortenResponse;
import com.kajal.URL.ShortnerAPI.dto.StatsResponse;
import com.kajal.URL.ShortnerAPI.entity.ShortUrl;
import com.kajal.URL.ShortnerAPI.entity.User;
import com.kajal.URL.ShortnerAPI.exception.UrlExpiredException;
import com.kajal.URL.ShortnerAPI.exception.UrlNotFoundException;
import com.kajal.URL.ShortnerAPI.repository.ShortUrlRepository;
import com.kajal.URL.ShortnerAPI.repository.UserRepository;
import com.kajal.URL.ShortnerAPI.util.ShortCodeGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UrlServiceImpl implements UrlService {

    private final ShortUrlRepository repository;
    private final UserRepository userRepository;
    private final ShortCodeGenerator codeGenerator;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    @Override
    public ShortenResponse shorten(ShortenRequest request, String email) {
        User owner = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("User not found: " + email));

        String code;
        do {
            code = codeGenerator.generate();
        } while (repository.existsByShortCode(code));

        ShortUrl entity = new ShortUrl();
        entity.setLongUrl(request.getLongUrl());
        entity.setShortCode(code);
        entity.setOwner(owner);
        if (request.getExpiryDays() != null) {
            entity.setExpiresAt(LocalDateTime.now().plusDays(request.getExpiryDays()));
        }
        repository.save(entity);

        return new ShortenResponse(code, baseUrl + "/" + code, entity.getLongUrl());
    }

    @Override
    @Transactional
    public String getOriginalUrl(String shortCode) {
        ShortUrl entity = repository.findByShortCode(shortCode)
                .orElseThrow(() -> new UrlNotFoundException(shortCode));

        if (entity.getExpiresAt() != null && entity.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new UrlExpiredException(shortCode);
        }

        entity.setClickCount(entity.getClickCount() + 1);
        return entity.getLongUrl();
    }

    @Override
    public StatsResponse getStats(String shortCode, String email) {
        ShortUrl entity = repository.findByShortCodeAndOwnerEmail(shortCode, email)
                .orElseThrow(() -> new UrlNotFoundException(shortCode));
        return toStats(entity);
    }

    @Override
    public List<StatsResponse> getMyUrls(String email) {
        return repository.findByOwnerEmailOrderByCreatedAtDesc(email)
                .stream()
                .map(this::toStats)
                .toList();
    }

    @Override
    @Transactional
    public void deleteUrl(String shortCode, String email) {
        ShortUrl entity = repository.findByShortCodeAndOwnerEmail(shortCode, email)
                .orElseThrow(() -> new UrlNotFoundException(shortCode));
        repository.delete(entity);
    }

    private StatsResponse toStats(ShortUrl e) {
        return new StatsResponse(e.getShortCode(), e.getLongUrl(), e.getClickCount(),
                e.getCreatedAt(), e.getExpiresAt());
    }
}