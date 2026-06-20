package com.cts.safetydesk.entity;

import java.time.LocalDateTime;

import com.cts.safetydesk.enums.ReportScope;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * EHSReport (Story 23): a generated analytics snapshot.
 * Fields per story: ReportID, Scope, Metrics, GeneratedDate.
 */
@Entity
@Table(name = "ehs_report")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EHSReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "report_id")
    private Long reportId;

    @Enumerated(EnumType.STRING)
    @Column(name = "scope", nullable = false)
    private ReportScope scope;

    @Lob
    @Column(name = "metrics", nullable = false, columnDefinition = "TEXT")
    private String metrics;

    @Column(name = "generated_date", nullable = false)
    private LocalDateTime generatedDate;
}
