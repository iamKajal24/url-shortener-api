package com.kajal.URL.ShortnerAPI.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class StatsResponse {
    private String shortCode;
    private String longUrl;
    private long clickCount;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
}