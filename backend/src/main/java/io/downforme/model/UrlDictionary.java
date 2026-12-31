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
@Table(name = "url_dictionary")
public class UrlDictionary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "url_id")
    private Long urlId;

    @Column(name = "url", nullable = false, unique = true)
    private String url;

    @Column(name = "last_checked_timestamp", nullable = false)
    private Instant lastCheckedTimestamp;

    @Column(name = "last_checked_day", nullable = false)
    private LocalDate lastCheckedDay;

    public UrlDictionary() {
    }

    public UrlDictionary(String url, Instant lastCheckedTimestamp, LocalDate lastCheckedDay) {
        this.url = url;
        this.lastCheckedTimestamp = lastCheckedTimestamp;
        this.lastCheckedDay = lastCheckedDay;
    }

    public Long getUrlId() {
        return urlId;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public Instant getLastCheckedTimestamp() {
        return lastCheckedTimestamp;
    }

    public void setLastCheckedTimestamp(Instant lastCheckedTimestamp) {
        this.lastCheckedTimestamp = lastCheckedTimestamp;
    }

    public LocalDate getLastCheckedDay() {
        return lastCheckedDay;
    }

    public void setLastCheckedDay(LocalDate lastCheckedDay) {
        this.lastCheckedDay = lastCheckedDay;
    }
}
