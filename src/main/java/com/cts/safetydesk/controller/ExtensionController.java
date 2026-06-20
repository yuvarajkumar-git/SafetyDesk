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

import com.cts.safetydesk.dto.request.ExtensionDecisionRequest;
import com.cts.safetydesk.dto.request.ExtensionRequest;
import com.cts.safetydesk.dto.response.ExtensionResponse;
import com.cts.safetydesk.enums.ExtensionStatus;
import com.cts.safetydesk.service.ExtensionService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * REST endpoints for PermitExtension (Story 20).
 * Base path: /api/extensions
 */
@Slf4j
@RestController
@RequestMapping("/api/extensions")
@RequiredArgsConstructor
public class ExtensionController {

    private final ExtensionService extensionService;

    @PostMapping
    public ResponseEntity<ExtensionResponse> request(
            @Valid @RequestBody ExtensionRequest request) {
        ExtensionResponse created = extensionService.requestExtension(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ExtensionResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(extensionService.getExtensionById(id));
    }

    @GetMapping
    public ResponseEntity<List<ExtensionResponse>> search(
            @RequestParam(required = false) Long permitId,
            @RequestParam(required = false) ExtensionStatus status,
            @RequestParam(required = false) Long requestedById,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime toDate) {
        List<ExtensionResponse> results = extensionService.searchExtensions(
                permitId, status, requestedById, fromDate, toDate);
        return ResponseEntity.ok(results);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ExtensionResponse> update(
            @PathVariable Long id, @Valid @RequestBody ExtensionRequest request) {
        return ResponseEntity.ok(extensionService.updateExtension(id, request));
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<ExtensionResponse> approve(
            @PathVariable Long id, @Valid @RequestBody ExtensionDecisionRequest request) {
        return ResponseEntity.ok(extensionService.approveExtension(id, request));
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<ExtensionResponse> reject(
            @PathVariable Long id, @Valid @RequestBody ExtensionDecisionRequest request) {
        return ResponseEntity.ok(extensionService.rejectExtension(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        extensionService.deleteExtension(id);
        return ResponseEntity.ok().build();
    }
}
