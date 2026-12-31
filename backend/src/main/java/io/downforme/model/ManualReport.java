package io.downforme.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "manual_report")
public class ManualReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "url_id", nullable = false)
    private Long urlId;

    @Column(name = "url", nullable = false)
    private String url;

    @Column(name = "report_time_stamp", nullable = false)
    private Instant reportTimeStamp;

    @Column(name = "report_date", nullable = false)
    private LocalDate reportDate;

    public ManualReport() {
    }

    public ManualReport(Long urlId, String url, Instant reportTimeStamp, LocalDate reportDate) {
        this.urlId = urlId;
        this.url = url;
        this.reportTimeStamp = reportTimeStamp;
        this.reportDate = reportDate;
    }

    public Long getId() {
        return id;
    }

    public Long getUrlId() {
        return urlId;
    }

    public String getUrl() {
        return url;
    }

    public Instant getReportTimeStamp() {
        return reportTimeStamp;
    }

    public LocalDate getReportDate() {
        return reportDate;
    }
}
