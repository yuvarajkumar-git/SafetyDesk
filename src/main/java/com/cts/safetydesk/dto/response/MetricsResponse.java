package com.cts.safetydesk.dto.response;

import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * The Story 23 KPI bundle.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MetricsResponse {

    private long totalIncidents;
    private long nearMissCount;
    private double nearMissFrequencyRate;
    private double inspectionCompletionRate;     // percent
    private double correctiveActionClosureRate;  // percent
    private double permitComplianceRate;         // percent

    private Double ltifr;
    private Double trifr;
    private Long regulatoryObligationsOverdue;
}
