package io.downforme.dto;

import java.time.Instant;
import java.time.LocalDate;

public record ReportResponse(
        Long urlId,
        String url,
        String reportType,
        Instant reportedAt,
        LocalDate reportDate,
        String message
) {
}
