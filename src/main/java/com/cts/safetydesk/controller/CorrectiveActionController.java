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

import com.cts.safetydesk.dto.request.CorrectiveActionBatchRequest;
import com.cts.safetydesk.dto.request.CorrectiveActionRequest;
import com.cts.safetydesk.dto.response.CorrectiveActionResponse;
import com.cts.safetydesk.enums.CorrectiveActionStatus;
import com.cts.safetydesk.service.CorrectiveActionService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * REST endpoints for CorrectiveAction (Story 14).
 * Base path: /api/corrective-actions
 */
@Slf4j
@RestController
@RequestMapping("/api/corrective-actions")
@RequiredArgsConstructor
public class CorrectiveActionController {

    private final CorrectiveActionService actionService;

    @PostMapping
    public ResponseEntity<CorrectiveActionResponse> create(
            @Valid @RequestBody CorrectiveActionRequest request) {
        CorrectiveActionResponse created = actionService.createAction(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(created);
    }

    @PostMapping("/batch")
    public ResponseEntity<List<CorrectiveActionResponse>> createBatch(
            @Valid @RequestBody CorrectiveActionBatchRequest request) {
        List<CorrectiveActionResponse> created = actionService.createActionsBatch(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CorrectiveActionResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(actionService.getActionById(id));
    }

    @GetMapping
    public ResponseEntity<List<CorrectiveActionResponse>> search(
            @RequestParam(required = false) Long incidentId,
            @RequestParam(required = false) Long assignedToId,
            @RequestParam(required = false) CorrectiveActionStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(required = false) Boolean overdue) {
        List<CorrectiveActionResponse> results = actionService.searchActions(
                incidentId, assignedToId, status, fromDate, toDate, overdue);
        return ResponseEntity.ok(results);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CorrectiveActionResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody CorrectiveActionRequest request) {
        return ResponseEntity.ok(actionService.updateAction(id, request));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<CorrectiveActionResponse> updateStatus(
            @PathVariable Long id,
            @RequestParam CorrectiveActionStatus status,
            @RequestParam(required = false) Long verifiedById) {
        return ResponseEntity.ok(actionService.updateStatus(id, status, verifiedById));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        actionService.deleteAction(id);
        return ResponseEntity.ok().build();
    }
}
