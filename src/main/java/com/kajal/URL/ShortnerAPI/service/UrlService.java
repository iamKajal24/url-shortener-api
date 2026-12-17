package com.kajal.URL.ShortnerAPI.service;

import java.util.List;

import com.kajal.URL.ShortnerAPI.dto.ShortenRequest;
import com.kajal.URL.ShortnerAPI.dto.ShortenResponse;
import com.kajal.URL.ShortnerAPI.dto.StatsResponse;

public interface UrlService {

    ShortenResponse shorten(ShortenRequest request, String email);

    String getOriginalUrl(String shortCode);

    StatsResponse getStats(String shortCode, String email);

    List<StatsResponse> getMyUrls(String email);

    void deleteUrl(String shortCode, String email);
}
