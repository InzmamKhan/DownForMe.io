package io.downforme.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CheckRequest(
        @NotBlank(message = "URL is required")
        @Size(max = 2048, message = "URL is too long")
        String url,
        @JsonProperty("current_timestamp")
        String currentTimestamp,
        @JsonProperty("current_date")
        String currentDate
) {
}
