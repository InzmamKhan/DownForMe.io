package io.downforme.service;

import io.downforme.dto.AutoReportDTO;
import io.downforme.dto.GraphResponse;
import io.downforme.dto.ManualReportDTO;
import io.downforme.exception.NoPreviousDataException;
import io.downforme.model.UrlDictionary;
import io.downforme.repository.ManualReportRepository;
import io.downforme.repository.SystemReportRepository;
import io.downforme.repository.UrlDictionaryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class GraphService {

    private static final DateTimeFormatter LABEL_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yy");

    private final UrlNormalizer urlNormalizer;
    private final UrlDictionaryRepository urlDictionaryRepository;
    private final SystemReportRepository systemReportRepository;
    private final ManualReportRepository manualReportRepository;

    public GraphService(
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

    @Transactional(readOnly = true)
    public GraphResponse getSevenDayGraph(String rawUrl) {
        UrlNormalizer.NormalizedUrl normalized = urlNormalizer.normalizeAndValidate(rawUrl);

        UrlDictionary entry = urlDictionaryRepository.findByUrl(normalized.urlString())
                .orElseThrow(() -> new NoPreviousDataException("No previous report data found for " + normalized.urlString()));

        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        LocalDate startDate = today.minusDays(6);

        List<Object[]> systemRows = systemReportRepository.countDailyByUrlId(entry.getUrlId(), startDate, today);
        List<Object[]> manualRows = manualReportRepository.countDailyByUrlId(entry.getUrlId(), startDate, today);

        Map<String, Long> autoMap = toOrderedMap(systemRows);
        Map<String, Long> manualMap = toOrderedMap(manualRows);

        List<String> xLabels = new ArrayList<>(7);
        List<Long> manualY = new ArrayList<>(7);
        List<Long> autoY = new ArrayList<>(7);

        for (int i = 0; i < 7; i++) {
            String key = startDate.plusDays(i).format(LABEL_FORMAT);
            xLabels.add(key);
            manualY.add(manualMap.getOrDefault(key, 0L));
            autoY.add(autoMap.getOrDefault(key, 0L));
        }

        AutoReportDTO autoReportDTO = new AutoReportDTO(entry.getUrlId(), entry.getUrl(), autoMap);
        ManualReportDTO manualReportDTO = new ManualReportDTO(entry.getUrlId(), entry.getUrl(), manualMap);

        return new GraphResponse(
                true,
                entry.getUrl(),
                xLabels,
                manualY,
                autoY,
                manualReportDTO,
                autoReportDTO,
                "Loaded 7-day report history."
        );
    }

    private Map<String, Long> toOrderedMap(List<Object[]> rows) {
        Map<String, Long> result = new LinkedHashMap<>();
        for (Object[] row : rows) {
            LocalDate date;
            if (row[0] instanceof Date sqlDate) {
                date = sqlDate.toLocalDate();
            } else if (row[0] instanceof LocalDate ld) {
                date = ld;
            } else {
                date = LocalDate.parse(String.valueOf(row[0]));
            }
            long count = ((Number) row[1]).longValue();
            result.put(date.format(LABEL_FORMAT), count);
        }
        return result;
    }
}
