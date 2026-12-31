package io.downforme.controller;

import io.downforme.dto.CheckRequest;
import io.downforme.dto.CheckResponse;
import io.downforme.dto.GraphRequest;
import io.downforme.dto.GraphResponse;
import io.downforme.dto.ReportRequest;
import io.downforme.dto.ReportResponse;
import io.downforme.service.GraphService;
import io.downforme.service.ReportService;
import io.downforme.service.SiteCheckService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class DownForMeController {

    private final SiteCheckService siteCheckService;
    private final ReportService reportService;
    private final GraphService graphService;

    public DownForMeController(
            SiteCheckService siteCheckService,
            ReportService reportService,
            GraphService graphService
    ) {
        this.siteCheckService = siteCheckService;
        this.reportService = reportService;
        this.graphService = graphService;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "ok",
                "service", "DownForMe.io",
                "timestamp", Instant.now().toString()
        ));
    }

    @PostMapping("/check")
    public ResponseEntity<CheckResponse> checkUrl(@Valid @RequestBody CheckRequest request) {
        return ResponseEntity.ok(siteCheckService.checkSite(request.url()));
    }

    @PostMapping("/graph")
    public ResponseEntity<GraphResponse> getGraph(@Valid @RequestBody GraphRequest request) {
        return ResponseEntity.ok(graphService.getSevenDayGraph(request.url()));
    }

    @PostMapping("/reports/system")
    public ResponseEntity<ReportResponse> submitSystemReport(@Valid @RequestBody ReportRequest request) {
        return ResponseEntity.ok(reportService.recordSystemReport(request.url()));
    }

    @PostMapping("/reports/manual")
    public ResponseEntity<ReportResponse> submitManualReport(@Valid @RequestBody ReportRequest request) {
        return ResponseEntity.ok(reportService.recordManualReport(request.url()));
    }
}
