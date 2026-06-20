package com.cts.safetydesk.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.cts.safetydesk.entity.IncidentReport;
import com.cts.safetydesk.enums.IncidentType;
import com.cts.safetydesk.enums.Severity;

/**
 * Data access for IncidentReport.
 * JpaSpecificationExecutor enables dynamic filtering (Story 12 query requirements).
 */
@Repository
public interface IncidentReportRepository
        extends JpaRepository<IncidentReport, Long>, JpaSpecificationExecutor<IncidentReport> {
	long countBySiteIdAndIncidentDateBetween(Long siteId, LocalDate from, LocalDate to);
    long countByIncidentDateBetween(LocalDate from, LocalDate to);
    long countByIncidentTypeAndIncidentDateBetween(IncidentType type, LocalDate from, LocalDate to);
    long countBySiteIdAndIncidentTypeAndIncidentDateBetween(
            Long siteId, IncidentType type, LocalDate from, LocalDate to);
    long countByIncidentTypeAndSeverityInAndIncidentDateBetween(
            IncidentType type, List<Severity> severities, LocalDate from, LocalDate to);
    long countBySiteIdAndIncidentTypeAndSeverityInAndIncidentDateBetween(
            Long siteId, IncidentType type, List<Severity> severities, LocalDate from, LocalDate to);
}
