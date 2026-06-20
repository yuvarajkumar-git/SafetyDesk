package com.cts.safetydesk.service.impl;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cts.safetydesk.dto.request.HealthRecordRequest;
import com.cts.safetydesk.dto.response.HealthRecordResponse;
import com.cts.safetydesk.entity.HealthRecord;
import com.cts.safetydesk.entity.User;
import com.cts.safetydesk.enums.AssessmentType;
import com.cts.safetydesk.enums.FitnessDecision;
import com.cts.safetydesk.enums.HealthRecordStatus;
import com.cts.safetydesk.enums.NotificationCategory;
import com.cts.safetydesk.enums.Role;
import com.cts.safetydesk.exception.AccessForbiddenException;
import com.cts.safetydesk.exception.ResourceNotFoundException;
import com.cts.safetydesk.mapper.HealthRecordMapper;
import com.cts.safetydesk.repository.HealthRecordRepository;
import com.cts.safetydesk.repository.UserRepository;
import com.cts.safetydesk.repository.spec.HealthRecordSpecification;
import com.cts.safetydesk.security.CurrentUser;
import com.cts.safetydesk.service.AuditLogService;
import com.cts.safetydesk.service.HealthRecordService;
import com.cts.safetydesk.service.NotificationService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class HealthRecordServiceImpl implements HealthRecordService {

    private final HealthRecordRepository healthRecordRepository;
    private final UserRepository userRepository;
    private final HealthRecordMapper healthRecordMapper;
    private final AuditLogService auditLogService;
    private final NotificationService notificationService;
    private final CurrentUser currentUser;

    private static final String ENTITY_TYPE = "HealthRecord";

    @Override
    @Transactional
    public HealthRecordResponse createHealthRecord(HealthRecordRequest request) {
        log.info("Creating {} health record for employee {}",
                request.getAssessmentType(), request.getEmployeeId());

        // Story 21: ConductedByID must be a User with Role = OHNurse (role check needs the User)
        User conductor = userRepository.findById(request.getConductedById())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Conductor (User) not found with id: " + request.getConductedById()));
        if (conductor.getRole() != Role.OH_NURSE) {
            throw new IllegalArgumentException(
                    "ConductedBy must have role OHNurse. User " + request.getConductedById()
                            + " has role " + conductor.getRole().getLabel());
        }

        boolean requiresNext = request.getAssessmentType() == AssessmentType.PERIODIC
                || request.getAssessmentType() == AssessmentType.POST_INCIDENT;
        if (requiresNext && request.getNextAssessmentDate() == null) {
            throw new IllegalArgumentException(
                    "NextAssessmentDate is required for " + request.getAssessmentType().getLabel() + " assessments");
        }
        if (request.getNextAssessmentDate() != null && !request.getNextAssessmentDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("NextAssessmentDate must be a future date");
        }

        // Employee existence is validated inside the mapper (loads or throws)
        HealthRecord record = healthRecordMapper.toEntity(request);
        record.setStatus(HealthRecordStatus.COMPLETED);

        HealthRecord saved = healthRecordRepository.save(record);
        auditLogService.record(currentUser.id(), "CREATE_HEALTH_RECORD", ENTITY_TYPE, saved.getHealthRecordId());

        if (saved.getFitnessDecision() == FitnessDecision.TEMPORARY_UNFIT
                || saved.getFitnessDecision() == FitnessDecision.PERMANENTLY_UNFIT) {
            log.info("Employee {} flagged for restricted duty ({})",
                    saved.getEmployee().getUserId(), saved.getFitnessDecision().getLabel());
        }

        log.info("Health record created with id: {}", saved.getHealthRecordId());
        return healthRecordMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public HealthRecordResponse getHealthRecordById(Long healthRecordId) {
        HealthRecord record = findOrThrow(healthRecordId);
        enforcePii(record.getEmployee().getUserId());   // Story 21 PII
        return healthRecordMapper.toResponse(record);
    }

    @Override
    @Transactional(readOnly = true)
    public List<HealthRecordResponse> searchHealthRecords(Long employeeId, AssessmentType assessmentType,
                                                          FitnessDecision fitnessDecision, HealthRecordStatus status,
                                                          Long conductedById,
                                                          LocalDate assessmentFrom, LocalDate assessmentTo,
                                                          LocalDate nextFrom, LocalDate nextTo) {
        Long effectiveEmployeeId = employeeId;
        if (!currentUser.hasAnyRole(Role.OH_NURSE, Role.EHS_MANAGER)) {
            effectiveEmployeeId = currentUser.id();
        }
        var spec = HealthRecordSpecification.build(effectiveEmployeeId, assessmentType, fitnessDecision, status,
                conductedById, assessmentFrom, assessmentTo, nextFrom, nextTo);
        return healthRecordRepository.findAll(spec).stream()
                .map(healthRecordMapper::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public HealthRecordResponse updateHealthRecord(Long healthRecordId, HealthRecordRequest request) {
        HealthRecord record = findOrThrow(healthRecordId);

        User conductor = userRepository.findById(request.getConductedById())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Conductor (User) not found with id: " + request.getConductedById()));
        if (conductor.getRole() != Role.OH_NURSE) {
            throw new IllegalArgumentException(
                    "ConductedBy must have role OHNurse. User " + request.getConductedById()
                            + " has role " + conductor.getRole().getLabel());
        }

        boolean requiresNext = request.getAssessmentType() == AssessmentType.PERIODIC
                || request.getAssessmentType() == AssessmentType.POST_INCIDENT;
        if (requiresNext && request.getNextAssessmentDate() == null) {
            throw new IllegalArgumentException(
                    "NextAssessmentDate is required for " + request.getAssessmentType().getLabel() + " assessments");
        }
        if (request.getNextAssessmentDate() != null && !request.getNextAssessmentDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("NextAssessmentDate must be a future date");
        }

        HealthRecord updatedFields = healthRecordMapper.toEntity(request);
        record.setEmployee(updatedFields.getEmployee());
        record.setAssessmentType(updatedFields.getAssessmentType());
        record.setAssessmentDate(updatedFields.getAssessmentDate());
        record.setConductedBy(updatedFields.getConductedBy());
        record.setFitnessDecision(updatedFields.getFitnessDecision());
        record.setNextAssessmentDate(updatedFields.getNextAssessmentDate());

        HealthRecord updated = healthRecordRepository.save(record);
        auditLogService.record(currentUser.id(), "UPDATE_HEALTH_RECORD", ENTITY_TYPE, updated.getHealthRecordId());
        return healthRecordMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public HealthRecordResponse updateStatus(Long healthRecordId, HealthRecordStatus status) {
        HealthRecord record = findOrThrow(healthRecordId);
        record.setStatus(status);
        HealthRecord updated = healthRecordRepository.save(record);
        auditLogService.record(currentUser.id(),
                "UPDATE_HEALTH_RECORD_STATUS_" + status.name(), ENTITY_TYPE, updated.getHealthRecordId());
        return healthRecordMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public void deleteHealthRecord(Long healthRecordId) {
        HealthRecord record = findOrThrow(healthRecordId);
        healthRecordRepository.delete(record);
        auditLogService.record(currentUser.id(), "DELETE_HEALTH_RECORD", ENTITY_TYPE, healthRecordId);
    }

    @Override
    @Transactional
    public int remindUpcomingAssessments(int withinDays) {
        LocalDate today = LocalDate.now();
        LocalDate threshold = today.plusDays(withinDays);

        var spec = HealthRecordSpecification.build(null, null, null, null, null, null, null, today, threshold);
        List<HealthRecord> due = healthRecordRepository.findAll(spec);

        for (HealthRecord record : due) {
            notificationService.create(
                    record.getConductedBy().getUserId(),
                    "Health surveillance for employee " + record.getEmployee().getUserId()
                            + " is due on " + record.getNextAssessmentDate(),
                    NotificationCategory.HEALTH);
        }
        log.info("Sent {} health surveillance reminders", due.size());
        return due.size();
    }

    private void enforcePii(Long recordEmployeeId) {
        if (currentUser.hasAnyRole(Role.OH_NURSE, Role.EHS_MANAGER)) {
            return;
        }
        if (!currentUser.id().equals(recordEmployeeId)) {
            throw new AccessForbiddenException(
                    "Health records are accessible only to OH Nurse, EHS Manager, or the employee themselves");
        }
    }

    private HealthRecord findOrThrow(Long healthRecordId) {
        return healthRecordRepository.findById(healthRecordId)
                .orElseThrow(() -> new ResourceNotFoundException("Health record not found with id: " + healthRecordId));
    }
}
