package com.cts.safetydesk.service;

import java.time.LocalDate;
import java.util.List;

import com.cts.safetydesk.dto.response.EHSReportResponse;
import com.cts.safetydesk.dto.response.MetricsResponse;
import com.cts.safetydesk.enums.ReportScope;
import com.cts.safetydesk.enums.TrendGranularity;

public interface AnalyticsService {

    EHSReportResponse generateReport(ReportScope scope, Long siteId, Long departmentId,
                                     LocalDate fromDate, LocalDate toDate);

    EHSReportResponse getReportById(Long reportId);

    List<EHSReportResponse> getAllReports();

    EHSReportResponse updateReport(Long reportId, ReportScope scope, Long siteId, Long departmentId,
                                   LocalDate fromDate, LocalDate toDate);

    void deleteReport(Long reportId);

    // Trend analysis: a metrics bundle per time bucket in the range
    List<MetricsResponse> trend(Long siteId, LocalDate fromDate, LocalDate toDate, TrendGranularity granularity);

    String exportCsv(Long reportId);

    byte[] exportPdf(Long reportId);
}
