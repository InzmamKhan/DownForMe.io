package io.downforme.dto;

import java.util.Map;

public record ManualReportDTO(
        Long urlId,
        String url,
        Map<String, Long> dailyCounts
) {
}
