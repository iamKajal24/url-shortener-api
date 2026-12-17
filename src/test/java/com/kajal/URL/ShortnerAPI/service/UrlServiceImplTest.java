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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UrlServiceImplTest {

    private static final String EMAIL = "kajal@test.com";

    @Mock
    private ShortUrlRepository repository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ShortCodeGenerator codeGenerator;

    @InjectMocks
    private UrlServiceImpl urlService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(urlService, "baseUrl", "http://localhost:8080");
    }

    private User testUser() {
        User u = new User();
        u.setEmail(EMAIL);
        return u;
    }

    @Test
    void shorten_savesUrlAndReturnsShortLink() {
        ShortenRequest request = new ShortenRequest();
        request.setLongUrl("https://www.google.com");
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(testUser()));
        when(codeGenerator.generate()).thenReturn("abc123");
        when(repository.existsByShortCode("abc123")).thenReturn(false);

        ShortenResponse response = urlService.shorten(request, EMAIL);

        assertEquals("abc123", response.getShortCode());
        assertEquals("http://localhost:8080/abc123", response.getShortUrl());
        assertEquals("https://www.google.com", response.getLongUrl());
        verify(repository, times(1)).save(any(ShortUrl.class));
    }

    @Test
    void shorten_generatesNewCodeWhenCodeAlreadyExists() {
        ShortenRequest request = new ShortenRequest();
        request.setLongUrl("https://www.google.com");
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(testUser()));
        when(codeGenerator.generate()).thenReturn("dup111", "new222");
        when(repository.existsByShortCode("dup111")).thenReturn(true);
        when(repository.existsByShortCode("new222")).thenReturn(false);

        ShortenResponse response = urlService.shorten(request, EMAIL);

        assertEquals("new222", response.getShortCode());
        verify(codeGenerator, times(2)).generate();
    }

    @Test
    void shorten_setsExpiryDateWhenExpiryDaysGiven() {
        ShortenRequest request = new ShortenRequest();
        request.setLongUrl("https://www.google.com");
        request.setExpiryDays(7);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(testUser()));
        when(codeGenerator.generate()).thenReturn("abc123");
        when(repository.existsByShortCode("abc123")).thenReturn(false);

        urlService.shorten(request, EMAIL);

        ArgumentCaptor<ShortUrl> captor = ArgumentCaptor.forClass(ShortUrl.class);
        verify(repository).save(captor.capture());
        assertNotNull(captor.getValue().getExpiresAt());
        assertTrue(captor.getValue().getExpiresAt().isAfter(LocalDateTime.now().plusDays(6)));
    }

    @Test
    void getOriginalUrl_returnsLongUrlAndIncreasesClickCount() {
        ShortUrl entity = new ShortUrl();
        entity.setShortCode("abc123");
        entity.setLongUrl("https://www.google.com");
        when(repository.findByShortCode("abc123")).thenReturn(Optional.of(entity));

        String result = urlService.getOriginalUrl("abc123");

        assertEquals("https://www.google.com", result);
        assertEquals(1, entity.getClickCount());
    }

    @Test
    void getOriginalUrl_throwsWhenCodeNotFound() {
        when(repository.findByShortCode("nope")).thenReturn(Optional.empty());

        assertThrows(UrlNotFoundException.class, () -> urlService.getOriginalUrl("nope"));
    }

    @Test
    void getOriginalUrl_throwsWhenUrlExpired() {
        ShortUrl entity = new ShortUrl();
        entity.setShortCode("old123");
        entity.setLongUrl("https://www.google.com");
        entity.setExpiresAt(LocalDateTime.now().minusDays(1));
        when(repository.findByShortCode("old123")).thenReturn(Optional.of(entity));

        assertThrows(UrlExpiredException.class, () -> urlService.getOriginalUrl("old123"));
    }

    @Test
    void getStats_returnsStatsForOwner() {
        ShortUrl entity = new ShortUrl();
        entity.setShortCode("abc123");
        entity.setLongUrl("https://www.google.com");
        when(repository.findByShortCodeAndOwnerEmail("abc123", EMAIL)).thenReturn(Optional.of(entity));

        StatsResponse stats = urlService.getStats("abc123", EMAIL);

        assertEquals("abc123", stats.getShortCode());
    }

    @Test
    void getStats_throwsWhenLinkBelongsToSomeoneElse() {
        when(repository.findByShortCodeAndOwnerEmail("abc123", "other@test.com"))
                .thenReturn(Optional.empty());

        assertThrows(UrlNotFoundException.class,
                () -> urlService.getStats("abc123", "other@test.com"));
    }

    @Test
    void deleteUrl_deletesWhenOwnerMatches() {
        ShortUrl entity = new ShortUrl();
        when(repository.findByShortCodeAndOwnerEmail("abc123", EMAIL)).thenReturn(Optional.of(entity));

        urlService.deleteUrl("abc123", EMAIL);

        verify(repository).delete(entity);
    }

    @Test
    void deleteUrl_throwsWhenNotFound() {
        when(repository.findByShortCodeAndOwnerEmail("nope", EMAIL)).thenReturn(Optional.empty());

        assertThrows(UrlNotFoundException.class, () -> urlService.deleteUrl("nope", EMAIL));
        verify(repository, never()).delete(any());
    }
}