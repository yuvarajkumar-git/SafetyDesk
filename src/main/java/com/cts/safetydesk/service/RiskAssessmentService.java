package com.cts.safetydesk.service;

import java.time.LocalDate;
import java.util.List;

import com.cts.safetydesk.dto.request.RiskAssessmentRequest;
import com.cts.safetydesk.dto.response.RiskAssessmentResponse;
import com.cts.safetydesk.enums.RiskAssessmentStatus;

public interface RiskAssessmentService {

    RiskAssessmentResponse createAssessment(RiskAssessmentRequest request);

    RiskAssessmentResponse getAssessmentById(Long assessmentId);

    List<RiskAssessmentResponse> searchAssessments(Long hazardId, Integer minRating, Integer maxRating,
                                                   RiskAssessmentStatus status, Long assessedById,
                                                   LocalDate fromDate, LocalDate toDate);

    RiskAssessmentResponse updateAssessment(Long assessmentId, RiskAssessmentRequest request);

    RiskAssessmentResponse approveAssessment(Long assessmentId);

    void deleteAssessment(Long assessmentId);
}
