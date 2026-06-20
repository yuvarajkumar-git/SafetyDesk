package com.cts.safetydesk.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.cts.safetydesk.dto.request.HealthRecordRequest;
import com.cts.safetydesk.dto.response.HealthRecordResponse;
import com.cts.safetydesk.enums.AssessmentType;
import com.cts.safetydesk.enums.FitnessDecision;
import com.cts.safetydesk.enums.HealthRecordStatus;
import com.cts.safetydesk.service.HealthRecordService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * REST endpoints for HealthRecord (Story 21).
 * Base path: /api/health-records
 */
@Slf4j
@RestController
@RequestMapping("/api/health-records")
@RequiredArgsConstructor
public class HealthRecordController {

    private final HealthRecordService healthRecordService;

    @PostMapping
    public ResponseEntity<HealthRecordResponse> create(
            @Valid @RequestBody HealthRecordRequest request) {
        HealthRecordResponse created = healthRecordService.createHealthRecord(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<HealthRecordResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(healthRecordService.getHealthRecordById(id));
    }

    @GetMapping
    public ResponseEntity<List<HealthRecordResponse>> search(
            @RequestParam(required = false) Long employeeId,
            @RequestParam(required = false) AssessmentType assessmentType,
            @RequestParam(required = false) FitnessDecision fitnessDecision,
            @RequestParam(required = false) HealthRecordStatus status,
            @RequestParam(required = false) Long conductedById,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate assessmentFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate assessmentTo,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate nextFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate nextTo) {
        List<HealthRecordResponse> results = healthRecordService.searchHealthRecords(
                employeeId, assessmentType, fitnessDecision, status, conductedById,
                assessmentFrom, assessmentTo, nextFrom, nextTo);
        return ResponseEntity.ok(results);
    }

    @PutMapping("/{id}")
    public ResponseEntity<HealthRecordResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody HealthRecordRequest request) {
        return ResponseEntity.ok(healthRecordService.updateHealthRecord(id, request));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<HealthRecordResponse> updateStatus(
            @PathVariable Long id, @RequestParam HealthRecordStatus status) {
        return ResponseEntity.ok(healthRecordService.updateStatus(id, status));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        healthRecordService.deleteHealthRecord(id);
        return ResponseEntity.ok().build();
    }
}
