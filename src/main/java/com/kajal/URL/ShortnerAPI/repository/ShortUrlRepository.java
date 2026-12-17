package com.kajal.URL.ShortnerAPI.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kajal.URL.ShortnerAPI.entity.ShortUrl;

public interface ShortUrlRepository extends JpaRepository<ShortUrl, Long> {

    Optional<ShortUrl> findByShortCode(String shortCode);

    boolean existsByShortCode(String shortCode);

    List<ShortUrl> findByOwnerEmailOrderByCreatedAtDesc(String email);

    Optional<ShortUrl> findByShortCodeAndOwnerEmail(String shortCode, String email);
}
