package com.cts.safetydesk.dto.response;

import java.time.LocalDate;

import com.cts.safetydesk.enums.RiskAssessmentStatus;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RiskAssessmentResponse {

    private Long assessmentId;
    private Long hazardId;
    private String taskDescription;
    private Integer likelihood;
    private Integer severity;
    private Integer riskRating;   // numeric score 1-25
    private String existingControls;
    private String additionalControls;
    private String residualRisk;
    private Long assessedById;
    private LocalDate assessmentDate;
    private RiskAssessmentStatus status;
}
