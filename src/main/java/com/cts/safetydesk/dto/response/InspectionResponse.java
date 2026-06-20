package com.cts.safetydesk.dto.response;

import java.time.LocalDate;

import com.cts.safetydesk.enums.InspectionStatus;
import com.cts.safetydesk.enums.InspectionType;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class InspectionResponse {

    private Long scheduleId;
    private Long siteId;
    private InspectionType inspectionType;
    private Long assignedOfficerId;
    private LocalDate plannedDate;
    private InspectionStatus status;
}
