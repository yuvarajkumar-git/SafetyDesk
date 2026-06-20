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

import com.cts.safetydesk.dto.request.FindingBatchRequest;
import com.cts.safetydesk.dto.request.FindingRequest;
import com.cts.safetydesk.dto.response.FindingResponse;
import com.cts.safetydesk.enums.FindingStatus;
import com.cts.safetydesk.enums.FindingType;
import com.cts.safetydesk.enums.RiskLevel;
import com.cts.safetydesk.service.FindingService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * REST endpoints for InspectionFinding (Story 18).
 * Base path: /api/findings
 */
@Slf4j
@RestController
@RequestMapping("/api/findings")
@RequiredArgsConstructor
public class FindingController {

    private final FindingService findingService;

    @PostMapping
    public ResponseEntity<FindingResponse> create(
            @Valid @RequestBody FindingRequest request) {
        FindingResponse created = findingService.createFinding(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(created);
    }

    @PostMapping("/batch")
    public ResponseEntity<List<FindingResponse>> createBatch(
            @Valid @RequestBody FindingBatchRequest request) {
        List<FindingResponse> created = findingService.createFindingsBatch(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FindingResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(findingService.getFindingById(id));
    }

    @GetMapping
    public ResponseEntity<List<FindingResponse>> search(
            @RequestParam(required = false) Long scheduleId,
            @RequestParam(required = false) FindingType findingType,
            @RequestParam(required = false) RiskLevel riskLevel,
            @RequestParam(required = false) FindingStatus status,
            @RequestParam(required = false) Long assignedToId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        List<FindingResponse> results = findingService.searchFindings(
                scheduleId, findingType, riskLevel, status, assignedToId, fromDate, toDate);
        return ResponseEntity.ok(results);
    }

    @PutMapping("/{id}")
    public ResponseEntity<FindingResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody FindingRequest request) {
        return ResponseEntity.ok(findingService.updateFinding(id, request));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<FindingResponse> updateStatus(
            @PathVariable Long id, @RequestParam FindingStatus status) {
        return ResponseEntity.ok(findingService.updateStatus(id, status));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        findingService.deleteFinding(id);
        return ResponseEntity.ok().build();
    }
}
