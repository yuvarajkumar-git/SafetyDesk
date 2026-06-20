package com.cts.safetydesk.controller;

import java.time.LocalDateTime;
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

import com.cts.safetydesk.dto.request.PermitApprovalRequest;
import com.cts.safetydesk.dto.request.PermitRequest;
import com.cts.safetydesk.dto.request.PermitUpdateRequest;
import com.cts.safetydesk.dto.response.PermitResponse;
import com.cts.safetydesk.enums.PermitStatus;
import com.cts.safetydesk.enums.PermitType;
import com.cts.safetydesk.service.PermitService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * REST endpoints for WorkPermit (Story 19).
 * Base path: /api/permits
 */
@Slf4j
@RestController
@RequestMapping("/api/permits")
@RequiredArgsConstructor
public class PermitController {

    private final PermitService permitService;

    @PostMapping
    public ResponseEntity<PermitResponse> create(
            @Valid @RequestBody PermitRequest request) {
        PermitResponse created = permitService.createPermit(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PermitResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(permitService.getPermitById(id));
    }

    @GetMapping
    public ResponseEntity<List<PermitResponse>> search(
            @RequestParam(required = false) Long siteId,
            @RequestParam(required = false) PermitType permitType,
            @RequestParam(required = false) PermitStatus status,
            @RequestParam(required = false) String workLocation,
            @RequestParam(required = false) Long issuedToId,
            @RequestParam(required = false) Long approvedById,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fromDateTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime toDateTime) {
        List<PermitResponse> results = permitService.searchPermits(
                siteId, permitType, status, workLocation, issuedToId, approvedById, fromDateTime, toDateTime);
        return ResponseEntity.ok(results);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PermitResponse> update(
            @PathVariable Long id, @Valid @RequestBody PermitUpdateRequest request) {
        return ResponseEntity.ok(permitService.updatePermit(id, request));
    }

    @PutMapping("/{id}/submit")
    public ResponseEntity<PermitResponse> submit(@PathVariable Long id) {
        return ResponseEntity.ok(permitService.submitForApproval(id));
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<PermitResponse> approve(
            @PathVariable Long id, @Valid @RequestBody PermitApprovalRequest request) {
        return ResponseEntity.ok(permitService.approvePermit(id, request));
    }

    @PutMapping("/{id}/activate")
    public ResponseEntity<PermitResponse> activate(@PathVariable Long id) {
        return ResponseEntity.ok(permitService.activatePermit(id));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<PermitResponse> updateStatus(
            @PathVariable Long id, @RequestParam PermitStatus status) {
        return ResponseEntity.ok(permitService.updateStatus(id, status));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        permitService.deletePermit(id);
        return ResponseEntity.ok().build();
    }
}
