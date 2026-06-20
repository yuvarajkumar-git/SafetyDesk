package com.cts.safetydesk.dto.response;

import java.time.LocalDate;

import com.cts.safetydesk.enums.AssessmentType;
import com.cts.safetydesk.enums.FitnessDecision;
import com.cts.safetydesk.enums.HealthRecordStatus;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class HealthRecordResponse {

    private Long healthRecordId;
    private Long employeeId;
    private AssessmentType assessmentType;
    private LocalDate assessmentDate;
    private Long conductedById;
    private FitnessDecision fitnessDecision;
    private LocalDate nextAssessmentDate;
    private HealthRecordStatus status;
    private boolean restrictedDuty; // derived flag (Story 21)
}
