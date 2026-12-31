package io.downforme.dto;

import java.util.Map;

public record AutoReportDTO(
        Long urlId,
        String url,
        Map<String, Long> dailyCounts
) {
}
