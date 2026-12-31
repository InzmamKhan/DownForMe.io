package io.downforme.service;

import io.downforme.dto.ReportResponse;
import io.downforme.model.ManualReport;
import io.downforme.model.SystemReport;
import io.downforme.model.UrlDictionary;
import io.downforme.repository.ManualReportRepository;
import io.downforme.repository.SystemReportRepository;
import io.downforme.repository.UrlDictionaryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

@Service
public class ReportService {

    private final UrlNormalizer urlNormalizer;
    private final UrlDictionaryRepository urlDictionaryRepository;
    private final SystemReportRepository systemReportRepository;
    private final ManualReportRepository manualReportRepository;

    public ReportService(
            UrlNormalizer urlNormalizer,
            UrlDictionaryRepository urlDictionaryRepository,
            SystemReportRepository systemReportRepository,
            ManualReportRepository manualReportRepository
    ) {
        this.urlNormalizer = urlNormalizer;
        this.urlDictionaryRepository = urlDictionaryRepository;
        this.systemReportRepository = systemReportRepository;
        this.manualReportRepository = manualReportRepository;
    }

    @Transactional
    public ReportResponse recordSystemReport(String rawUrl) {
        UrlNormalizer.NormalizedUrl normalized = urlNormalizer.normalizeAndValidate(rawUrl);
        Instant now = Instant.now();
        LocalDate today = LocalDate.now(ZoneOffset.UTC);

        UrlDictionary entry = upsertUrlDictionary(normalized.urlString(), now, today);
        SystemReport report = new SystemReport(entry.getUrlId(), entry.getUrl(), now, today);
        systemReportRepository.save(report);

        return new ReportResponse(
                entry.getUrlId(),
                entry.getUrl(),
                "SYSTEM",
                now,
                today,
                "Outage report saved to SystemReport table."
        );
    }

    @Transactional
    public ReportResponse recordManualReport(String rawUrl) {
        UrlNormalizer.NormalizedUrl normalized = urlNormalizer.normalizeAndValidate(rawUrl);
        Instant now = Instant.now();
        LocalDate today = LocalDate.now(ZoneOffset.UTC);

        UrlDictionary entry = upsertUrlDictionary(normalized.urlString(), now, today);
        ManualReport report = new ManualReport(entry.getUrlId(), entry.getUrl(), now, today);
        manualReportRepository.save(report);

        return new ReportResponse(
                entry.getUrlId(),
                entry.getUrl(),
                "MANUAL",
                now,
                today,
                "Manual report saved to ManualReport table."
        );
    }

    private UrlDictionary upsertUrlDictionary(String normalizedUrl, Instant now, LocalDate today) {
        return urlDictionaryRepository.findByUrl(normalizedUrl)
                .map(existing -> {
                    existing.setLastCheckedTimestamp(now);
                    existing.setLastCheckedDay(today);
                    return urlDictionaryRepository.save(existing);
                })
                .orElseGet(() -> urlDictionaryRepository.save(new UrlDictionary(normalizedUrl, now, today)));
    }
}
