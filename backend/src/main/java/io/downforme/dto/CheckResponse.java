package io.downforme.dto;

import java.time.Instant;

public record CheckResponse(
        String url,
        String status,
        Integer statusCode,
        int attempts,
        String lastMethod,
        String message,
        Instant checkedAt
) {
}
