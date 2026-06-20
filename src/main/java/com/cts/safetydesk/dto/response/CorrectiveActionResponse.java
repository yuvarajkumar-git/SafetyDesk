package com.cts.safetydesk.dto.response;

import java.time.LocalDate;

import com.cts.safetydesk.enums.CorrectiveActionStatus;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CorrectiveActionResponse {

    private Long actionId;
    private Long incidentId;
    private String description;
    private Long assignedToId;
    private LocalDate dueDate;
    private LocalDate closedDate;
    private Long verifiedById;
    private CorrectiveActionStatus status;
}
