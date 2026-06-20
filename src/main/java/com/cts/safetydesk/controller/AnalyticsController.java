package com.cts.safetydesk.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cts.safetydesk.dto.response.EHSReportResponse;
import com.cts.safetydesk.dto.response.MetricsResponse;
import com.cts.safetydesk.enums.ReportScope;
import com.cts.safetydesk.enums.TrendGranularity;
import com.cts.safetydesk.service.AnalyticsService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Analytics / EHS reporting (Story 23).
 * Base path: /api/analytics. Restricted to EHSManager/ComplianceOfficer/Admin (see SecurityConfig).
 */
@Slf4j
@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @PostMapping("/reports")
    public ResponseEntity<EHSReportResponse> generate(
            @RequestParam(defaultValue = "PERIOD") ReportScope scope,
            @RequestParam(required = false) Long siteId,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        EHSReportResponse report = analyticsService.generateReport(scope, siteId, departmentId, fromDate, toDate);
        return ResponseEntity.ok(report);
    }

    @GetMapping("/reports/{id}")
    public ResponseEntity<EHSReportResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(analyticsService.getReportById(id));
    }

    @GetMapping("/reports")
    public ResponseEntity<List<EHSReportResponse>> getAll() {
        return ResponseEntity.ok(analyticsService.getAllReports());
    }

    @PutMapping("/reports/{id}")
    public ResponseEntity<EHSReportResponse> update(
            @PathVariable Long id,
            @RequestParam(defaultValue = "PERIOD") ReportScope scope,
            @RequestParam(required = false) Long siteId,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        EHSReportResponse report = analyticsService.updateReport(id, scope, siteId, departmentId, fromDate, toDate);
        return ResponseEntity.ok(report);
    }

    @DeleteMapping("/reports/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        analyticsService.deleteReport(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/trend")
    public ResponseEntity<List<MetricsResponse>> trend(
            @RequestParam(required = false) Long siteId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(defaultValue = "MONTHLY") TrendGranularity granularity) {
        return ResponseEntity.ok(analyticsService.trend(siteId, fromDate, toDate, granularity));
    }

    @GetMapping("/reports/{id}/export/csv")
    public ResponseEntity<String> exportCsv(@PathVariable Long id) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"ehs-report.csv\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(analyticsService.exportCsv(id));
    }

    @GetMapping("/reports/{id}/export/pdf")
    public ResponseEntity<byte[]> exportPdf(@PathVariable Long id) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"ehs-report.pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(analyticsService.exportPdf(id));
    }
}
