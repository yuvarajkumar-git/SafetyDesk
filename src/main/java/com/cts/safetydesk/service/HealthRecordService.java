package com.cts.safetydesk.service;

import java.time.LocalDate;
import java.util.List;

import com.cts.safetydesk.dto.request.HealthRecordRequest;
import com.cts.safetydesk.dto.response.HealthRecordResponse;
import com.cts.safetydesk.enums.AssessmentType;
import com.cts.safetydesk.enums.FitnessDecision;
import com.cts.safetydesk.enums.HealthRecordStatus;

public interface HealthRecordService {

    HealthRecordResponse createHealthRecord(HealthRecordRequest request);

    HealthRecordResponse getHealthRecordById(Long healthRecordId);

    List<HealthRecordResponse> searchHealthRecords(Long employeeId, AssessmentType assessmentType,
                                                   FitnessDecision fitnessDecision, HealthRecordStatus status,
                                                   Long conductedById,
                                                   LocalDate assessmentFrom, LocalDate assessmentTo,
                                                   LocalDate nextFrom, LocalDate nextTo);

    HealthRecordResponse updateHealthRecord(Long healthRecordId, HealthRecordRequest request);

    HealthRecordResponse updateStatus(Long healthRecordId, HealthRecordStatus status);

    void deleteHealthRecord(Long healthRecordId);

    int remindUpcomingAssessments(int withinDays);
}
