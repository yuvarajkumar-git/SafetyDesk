package com.cts.safetydesk.dto.response;

import java.time.LocalDate;

import com.cts.safetydesk.enums.FindingStatus;
import com.cts.safetydesk.enums.FindingType;
import com.cts.safetydesk.enums.RiskLevel;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class FindingResponse {

    private Long findingId;
    private Long scheduleId;
    private FindingType findingType;
    private String description;
    private String location;
    private RiskLevel riskLevel;
    private Long assignedToId;
    private LocalDate dueDate;
    private FindingStatus status;
}
