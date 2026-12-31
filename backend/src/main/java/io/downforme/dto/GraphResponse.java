package io.downforme.dto;

import java.util.List;

public record GraphResponse(
        boolean found,
        String url,
        List<String> x,
        List<Long> manualy,
        List<Long> autoy,
        ManualReportDTO manualReport,
        AutoReportDTO autoReport,
        String message
) {
}
