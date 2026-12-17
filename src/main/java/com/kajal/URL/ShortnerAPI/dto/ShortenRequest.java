package com.kajal.URL.ShortnerAPI.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ShortenRequest {

    @Schema(description = "The long URL to shorten", example = "https://www.google.com")
    @NotBlank(message = "URL cannot be blank")
    @Pattern(regexp = "^https?://.+", message = "URL must start with http:// or https://")
    private String longUrl;

    @Schema(description = "Days after which the link expires (optional)", example = "7")
    @Min(value = 1, message = "Expiry must be at least 1 day")
    @Max(value = 365, message = "Expiry cannot be more than 365 days")
    private Integer expiryDays;

}
