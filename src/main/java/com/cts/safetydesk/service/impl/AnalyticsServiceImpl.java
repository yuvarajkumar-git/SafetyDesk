package com.cts.safetydesk.service.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.cts.safetydesk.dto.response.EHSReportResponse;
import com.cts.safetydesk.dto.response.MetricsResponse;
import com.cts.safetydesk.entity.EHSReport;
import com.cts.safetydesk.enums.CorrectiveActionStatus;
import com.cts.safetydesk.enums.IncidentType;
import com.cts.safetydesk.enums.InspectionStatus;
import com.cts.safetydesk.enums.PermitStatus;
import com.cts.safetydesk.enums.ReportScope;
import com.cts.safetydesk.enums.Severity;
import com.cts.safetydesk.enums.TrendGranularity;
import com.cts.safetydesk.exception.ResourceNotFoundException;
import com.cts.safetydesk.repository.CorrectiveActionRepository;
import com.cts.safetydesk.repository.EHSReportRepository;
import com.cts.safetydesk.repository.IncidentReportRepository;
import com.cts.safetydesk.repository.InspectionScheduleRepository;
import com.cts.safetydesk.repository.WorkPermitRepository;
import com.cts.safetydesk.security.CurrentUser;
import com.cts.safetydesk.service.AnalyticsService;
import com.cts.safetydesk.service.AuditLogService;
import com.cts.safetydesk.util.SimplePdfBuilder;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AnalyticsServiceImpl implements AnalyticsService {

    private final EHSReportRepository reportRepository;
    private final IncidentReportRepository incidentRepository;
    private final InspectionScheduleRepository inspectionRepository;
    private final CorrectiveActionRepository correctiveActionRepository;
    private final WorkPermitRepository permitRepository;
    private final AuditLogService auditLogService;
    private final CurrentUser currentUser;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final String ENTITY_TYPE = "EHSReport";
    private static final long DEFAULT_MAN_HOURS = 1_000_000L;

    @Override
    @Transactional
    public EHSReportResponse generateReport(ReportScope scope, Long siteId, Long departmentId,
                                            LocalDate fromDate, LocalDate toDate) {
        LocalDate to = (toDate != null) ? toDate : LocalDate.now();
        LocalDate from = (fromDate != null) ? fromDate : to.minusDays(30);
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("fromDate must not be after toDate");
        }

        MetricsResponse metrics = computeMetrics(siteId, from, to);

        EHSReport report = EHSReport.builder()
                .scope(scope)
                .metrics(writeMetrics(metrics))
                .generatedDate(LocalDateTime.now())
                .build();
        EHSReport saved = reportRepository.save(report);

        // Story 23: every report generation generates an audit entry
        auditLogService.record(currentUser.id(), "GENERATE_EHS_REPORT", ENTITY_TYPE, saved.getReportId());

        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public EHSReportResponse getReportById(Long reportId) {
        EHSReport report = reportRepository.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found with id: " + reportId));
        return toResponse(report);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EHSReportResponse> getAllReports() {
        List<EHSReportResponse> out = new ArrayList<>();
        for (EHSReport r : reportRepository.findAll()) {
            out.add(toResponse(r));
        }
        return out;
    }

    @Override
    @Transactional
    public EHSReportResponse updateReport(Long reportId, ReportScope scope, Long siteId, Long departmentId,
                                          LocalDate fromDate, LocalDate toDate) {
        EHSReport report = reportRepository.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found with id: " + reportId));

        LocalDate to = (toDate != null) ? toDate : LocalDate.now();
        LocalDate from = (fromDate != null) ? fromDate : to.minusDays(30);
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("fromDate must not be after toDate");
        }

        MetricsResponse metrics = computeMetrics(siteId, from, to);
        report.setScope(scope);
        report.setMetrics(writeMetrics(metrics));
        report.setGeneratedDate(LocalDateTime.now());

        EHSReport saved = reportRepository.save(report);
        auditLogService.record(currentUser.id(), "UPDATE_EHS_REPORT", ENTITY_TYPE, saved.getReportId());
        return toResponse(saved);
    }

    @Override
    @Transactional
    public void deleteReport(Long reportId) {
        EHSReport report = reportRepository.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found with id: " + reportId));
        reportRepository.delete(report);
        auditLogService.record(currentUser.id(), "DELETE_EHS_REPORT", ENTITY_TYPE, reportId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MetricsResponse> trend(Long siteId, LocalDate fromDate, LocalDate toDate,
                                       TrendGranularity granularity) {
        LocalDate to = (toDate != null) ? toDate : LocalDate.now();
        LocalDate from = (fromDate != null) ? fromDate : to.minusMonths(3);
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("fromDate must not be after toDate");
        }

        List<MetricsResponse> buckets = new ArrayList<>();
        LocalDate cursor = from;
        while (!cursor.isAfter(to)) {
            LocalDate bucketEnd = switch (granularity) {
                case DAILY -> cursor;
                case WEEKLY -> cursor.plusDays(6);
                case MONTHLY -> cursor.plusMonths(1).minusDays(1);
            };
            if (bucketEnd.isAfter(to)) {
                bucketEnd = to;
            }
            buckets.add(computeMetrics(siteId, cursor, bucketEnd));
            cursor = switch (granularity) {
                case DAILY -> cursor.plusDays(1);
                case WEEKLY -> cursor.plusDays(7);
                case MONTHLY -> cursor.plusMonths(1);
            };
        }
        return buckets;
    }

    @Override
    @Transactional(readOnly = true)
    public String exportCsv(Long reportId) {
        EHSReportResponse r = getReportById(reportId);
        MetricsResponse m = r.getMetrics();
        StringBuilder sb = new StringBuilder();
        sb.append("Metric,Value\n");
        sb.append("TotalIncidents,").append(m.getTotalIncidents()).append('\n');
        sb.append("NearMissCount,").append(m.getNearMissCount()).append('\n');
        sb.append("NearMissFrequencyRate,").append(m.getNearMissFrequencyRate()).append('\n');
        sb.append("InspectionCompletionRate,").append(m.getInspectionCompletionRate()).append('\n');
        sb.append("CorrectiveActionClosureRate,").append(m.getCorrectiveActionClosureRate()).append('\n');
        sb.append("PermitComplianceRate,").append(m.getPermitComplianceRate()).append('\n');
        sb.append("LTIFR,").append(m.getLtifr()).append('\n');
        sb.append("TRIFR,").append(m.getTrifr()).append('\n');
        sb.append("RegulatoryObligationsOverdue,").append(m.getRegulatoryObligationsOverdue()).append('\n');
        return sb.toString();
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] exportPdf(Long reportId) {
        EHSReportResponse r = getReportById(reportId);
        MetricsResponse m = r.getMetrics();
        List<String> lines = new ArrayList<>();
        lines.add("ReportID: " + r.getReportId());
        lines.add("Scope: " + r.getScope());
        lines.add("Generated: " + r.getGeneratedDate());
        lines.add("");
        lines.add("Metric | Value");
        lines.add("Total Incidents | " + m.getTotalIncidents());
        lines.add("Near Miss Count | " + m.getNearMissCount());
        lines.add("Near Miss Frequency Rate | " + m.getNearMissFrequencyRate());
        lines.add("Inspection Completion Rate (%) | " + m.getInspectionCompletionRate());
        lines.add("Corrective Action Closure Rate (%) | " + m.getCorrectiveActionClosureRate());
        lines.add("Permit Compliance Rate (%) | " + m.getPermitComplianceRate());
        lines.add("LTIFR | " + m.getLtifr());
        lines.add("TRIFR | " + m.getTrifr());
        lines.add("Regulatory Obligations Overdue | " + m.getRegulatoryObligationsOverdue());
        return SimplePdfBuilder.build("SafetyDesk EHS Report", lines);
    }

    // ===== core KPI computation =====

    private MetricsResponse computeMetrics(Long siteId, LocalDate from, LocalDate to) {
        long totalIncidents;
        long nearMiss;
        long lostTimeInjuries;
        long totalRecordableInjuries;
        List<Severity> lostTimeSeverity = List.of(Severity.SERIOUS, Severity.FATAL);
        List<Severity> recordableSeverity = List.of(
                Severity.MINOR, Severity.MODERATE, Severity.SERIOUS, Severity.FATAL);
        if (siteId != null) {
            totalIncidents = incidentRepository.countBySiteIdAndIncidentDateBetween(siteId, from, to);
            nearMiss = incidentRepository.countBySiteIdAndIncidentTypeAndIncidentDateBetween(
                    siteId, IncidentType.NEAR_MISS, from, to);
            lostTimeInjuries = incidentRepository.countBySiteIdAndIncidentTypeAndSeverityInAndIncidentDateBetween(
                    siteId, IncidentType.INJURY, lostTimeSeverity, from, to);
            totalRecordableInjuries = incidentRepository.countBySiteIdAndIncidentTypeAndSeverityInAndIncidentDateBetween(
                    siteId, IncidentType.INJURY, recordableSeverity, from, to);
        } else {
            totalIncidents = incidentRepository.countByIncidentDateBetween(from, to);
            nearMiss = incidentRepository.countByIncidentTypeAndIncidentDateBetween(
                    IncidentType.NEAR_MISS, from, to);
            lostTimeInjuries = incidentRepository.countByIncidentTypeAndSeverityInAndIncidentDateBetween(
                    IncidentType.INJURY, lostTimeSeverity, from, to);
            totalRecordableInjuries = incidentRepository.countByIncidentTypeAndSeverityInAndIncidentDateBetween(
                    IncidentType.INJURY, recordableSeverity, from, to);
        }

        long days = Math.max(1, java.time.temporal.ChronoUnit.DAYS.between(from, to) + 1);
        double nearMissFreq = round2((double) nearMiss / days * 30.0);

        long totalInspections = inspectionRepository.countByPlannedDateBetween(from, to);
        long completedInspections = inspectionRepository.countByStatusAndPlannedDateBetween(
                InspectionStatus.COMPLETED, from, to);
        double inspectionRate = percent(completedInspections, totalInspections);

        long totalActions = correctiveActionRepository.count();
        long verifiedActions = correctiveActionRepository.countByStatus(CorrectiveActionStatus.VERIFIED);
        double capaRate = percent(verifiedActions, totalActions);

        long totalPermits = permitRepository.count();
        long closedPermits = permitRepository.countByStatus(PermitStatus.CLOSED);
        double permitRate = percent(closedPermits, totalPermits);

        return MetricsResponse.builder()
                .totalIncidents(totalIncidents)
                .nearMissCount(nearMiss)
                .nearMissFrequencyRate(nearMissFreq)
                .inspectionCompletionRate(inspectionRate)
                .correctiveActionClosureRate(capaRate)
                .permitComplianceRate(permitRate)
                .ltifr(frequencyRate(lostTimeInjuries, DEFAULT_MAN_HOURS))
                .trifr(frequencyRate(totalRecordableInjuries, DEFAULT_MAN_HOURS))
                .regulatoryObligationsOverdue(0L)
                .build();
    }

    private double percent(long numerator, long denominator) {
        if (denominator == 0) return 0.0;
        return round2((double) numerator / denominator * 100.0);
    }

    private double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }

    private double frequencyRate(long numerator, long manHours) {
        if (manHours <= 0) return 0.0;
        return round2((double) numerator * 1_000_000.0 / manHours);
    }

    private EHSReportResponse toResponse(EHSReport r) {
        return EHSReportResponse.builder()
                .reportId(r.getReportId())
                .scope(r.getScope())
                .metrics(readMetrics(r.getMetrics()))
                .generatedDate(r.getGeneratedDate())
                .build();
    }

    private String writeMetrics(MetricsResponse metrics) {
        try {
            return objectMapper.writeValueAsString(metrics);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Unable to write EHS report metrics", e);
        }
    }

    private MetricsResponse readMetrics(String metrics) {
        try {
            return objectMapper.readValue(metrics, MetricsResponse.class);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Unable to read EHS report metrics", e);
        }
    }

}
