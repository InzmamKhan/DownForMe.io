package io.downforme.repository;

import io.downforme.model.SystemReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface SystemReportRepository extends JpaRepository<SystemReport, Long> {

    @Query(value = """
            SELECT d.day::date AS report_day, COUNT(sr.id) AS total_reports
            FROM generate_series(CAST(:startDate AS date), CAST(:endDate AS date), INTERVAL '1 day') AS d(day)
            LEFT JOIN system_report sr
              ON sr.url_id = :urlId
             AND sr.report_date = d.day::date
            GROUP BY d.day
            ORDER BY d.day ASC
            """, nativeQuery = true)
    List<Object[]> countDailyByUrlId(
            @Param("urlId") Long urlId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}
