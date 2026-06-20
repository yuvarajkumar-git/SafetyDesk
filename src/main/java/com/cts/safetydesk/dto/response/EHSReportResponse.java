package com.cts.safetydesk.dto.response;

import java.time.LocalDateTime;

import com.cts.safetydesk.enums.ReportScope;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class EHSReportResponse {

    private Long reportId;
    private ReportScope scope;
    private MetricsResponse metrics;
    private LocalDateTime generatedDate;
}
