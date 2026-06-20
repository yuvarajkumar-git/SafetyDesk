package com.cts.safetydesk.controller;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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

import com.cts.safetydesk.dto.request.HazardRequest;
import com.cts.safetydesk.dto.request.HazardUpdateRequest;
import com.cts.safetydesk.dto.response.HazardResponse;
import com.cts.safetydesk.enums.HazardStatus;
import com.cts.safetydesk.enums.HazardType;
import com.cts.safetydesk.service.HazardService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * REST endpoints for HazardRecord (Story 15).
 * Base path: /api/hazards
 */
@Slf4j
@RestController
@RequestMapping("/api/hazards")
@RequiredArgsConstructor
public class HazardController {

    private final HazardService hazardService;

    @PostMapping
    public ResponseEntity<HazardResponse> create(
            @Valid @RequestBody HazardRequest request) {
        HazardResponse created = hazardService.createHazard(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<HazardResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(hazardService.getHazardById(id));
    }

    // Paged + filtered list (Story 15). Default sort: IdentifiedDate descending.
    @GetMapping
    public ResponseEntity<Page<HazardResponse>> search(
            @RequestParam(required = false) Long siteId,
            @RequestParam(required = false) HazardType hazardType,
            @RequestParam(required = false) HazardStatus status,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) Long identifiedById,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("GET /api/hazards (search, paged)");
        Pageable pageable = PageRequest.of(page, size, Sort.by("identifiedDate").descending());
        Page<HazardResponse> results = hazardService.searchHazards(
                siteId, hazardType, status, location, identifiedById, fromDate, toDate, pageable);
        return ResponseEntity.ok(results);
    }

    @PutMapping("/{id}")
    public ResponseEntity<HazardResponse> update(
            @PathVariable Long id, @Valid @RequestBody HazardUpdateRequest request) {
        return ResponseEntity.ok(hazardService.updateHazard(id, request));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<HazardResponse> updateStatus(
            @PathVariable Long id, @RequestParam HazardStatus status) {
        return ResponseEntity.ok(hazardService.updateStatus(id, status));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        hazardService.deleteHazard(id);
        return ResponseEntity.ok().build();
    }
}
