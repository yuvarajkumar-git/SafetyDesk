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

import com.cts.safetydesk.dto.request.InspectionRequest;
import com.cts.safetydesk.dto.request.RecurringInspectionRequest;
import com.cts.safetydesk.dto.response.InspectionResponse;
import com.cts.safetydesk.enums.InspectionStatus;
import com.cts.safetydesk.enums.InspectionType;
import com.cts.safetydesk.service.InspectionService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * REST endpoints for InspectionSchedule (Story 17).
 * Base path: /api/inspections
 */
@Slf4j
@RestController
@RequestMapping("/api/inspections")
@RequiredArgsConstructor
public class InspectionController {

    private final InspectionService inspectionService;

    @PostMapping
    public ResponseEntity<InspectionResponse> schedule(
            @Valid @RequestBody InspectionRequest request) {
        InspectionResponse created = inspectionService.scheduleInspection(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(created);
    }

    @PostMapping("/recurring")
    public ResponseEntity<List<InspectionResponse>> scheduleRecurring(
            @Valid @RequestBody RecurringInspectionRequest request) {
        List<InspectionResponse> created = inspectionService.scheduleRecurring(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<InspectionResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(inspectionService.getInspectionById(id));
    }

    @GetMapping
    public ResponseEntity<List<InspectionResponse>> search(
            @RequestParam(required = false) Long siteId,
            @RequestParam(required = false) InspectionType inspectionType,
            @RequestParam(required = false) Long assignedOfficerId,
            @RequestParam(required = false) InspectionStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        List<InspectionResponse> results = inspectionService.searchInspections(
                siteId, inspectionType, assignedOfficerId, status, fromDate, toDate);
        return ResponseEntity.ok(results);
    }

    @PutMapping("/{id}")
    public ResponseEntity<InspectionResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody InspectionRequest request) {
        return ResponseEntity.ok(inspectionService.updateInspection(id, request));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<InspectionResponse> updateStatus(
            @PathVariable Long id, @RequestParam InspectionStatus status) {
        return ResponseEntity.ok(inspectionService.updateStatus(id, status));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        inspectionService.deleteInspection(id);
        return ResponseEntity.ok().build();
    }
}
