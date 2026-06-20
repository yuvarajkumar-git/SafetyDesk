package com.cts.safetydesk.mapper;

import java.time.LocalDate;

import org.springframework.stereotype.Component;

import com.cts.safetydesk.dto.request.RiskAssessmentRequest;
import com.cts.safetydesk.dto.response.RiskAssessmentResponse;
import com.cts.safetydesk.entity.HazardRecord;
import com.cts.safetydesk.entity.RiskAssessment;
import com.cts.safetydesk.exception.ResourceNotFoundException;
import com.cts.safetydesk.repository.HazardRecordRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class RiskAssessmentMapper {

    private final HazardRecordRepository hazardRepository;

    // Copies plain fields + resolves relationships. riskRating and status are set by the service.
    public RiskAssessment toEntity(RiskAssessmentRequest request) {
        HazardRecord hazard = hazardRepository.findById(request.getHazardId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Hazard not found with id: " + request.getHazardId()));

        return RiskAssessment.builder()
                .hazard(hazard)
                .taskDescription(request.getTaskDescription())
                .likelihood(request.getLikelihood())
                .severity(request.getSeverity())
                .existingControls(request.getExistingControls())
                .additionalControls(request.getAdditionalControls())
                .residualRisk(request.getResidualRisk())
                // assessedBy is set by the service from the authenticated user
                .assessmentDate(request.getAssessmentDate() != null
                        ? request.getAssessmentDate() : LocalDate.now())
                .build();
    }

    public RiskAssessmentResponse toResponse(RiskAssessment ra) {
        return RiskAssessmentResponse.builder()
                .assessmentId(ra.getAssessmentId())
                .hazardId(ra.getHazard() != null ? ra.getHazard().getHazardId() : null)
                .taskDescription(ra.getTaskDescription())
                .likelihood(ra.getLikelihood())
                .severity(ra.getSeverity())
                .riskRating(ra.getRiskRating())
                .existingControls(ra.getExistingControls())
                .additionalControls(ra.getAdditionalControls())
                .residualRisk(ra.getResidualRisk())
                .assessedById(ra.getAssessedBy() != null ? ra.getAssessedBy().getUserId() : null)
                .assessmentDate(ra.getAssessmentDate())
                .status(ra.getStatus())
                .build();
    }
}
