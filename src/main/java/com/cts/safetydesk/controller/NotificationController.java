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

import com.cts.safetydesk.dto.request.BulkStatusUpdateRequest;
import com.cts.safetydesk.dto.request.NotificationRequest;
import com.cts.safetydesk.dto.response.NotificationResponse;
import com.cts.safetydesk.enums.NotificationCategory;
import com.cts.safetydesk.enums.NotificationStatus;
import com.cts.safetydesk.service.NotificationService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * REST endpoints for Notification (Story 24).
 * Base path: /api/notifications
 */
@Slf4j
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @PostMapping
    public ResponseEntity<NotificationResponse> create(
            @Valid @RequestBody NotificationRequest request) {
        NotificationResponse created = notificationService.create(
                request.getUserId(), request.getMessage(), request.getCategory());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(created);
    }

    @GetMapping
    public ResponseEntity<List<NotificationResponse>> search(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) NotificationCategory category,
            @RequestParam(required = false) NotificationStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime toDate) {
        List<NotificationResponse> results = notificationService.search(userId, category, status, fromDate, toDate);
        return ResponseEntity.ok(results);
    }

    @GetMapping("/unread-count")
    public ResponseEntity<Long> unreadCount(@RequestParam Long userId) {
        return ResponseEntity.ok(notificationService.unreadCount(userId));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<NotificationResponse> updateStatus(
            @PathVariable Long id, @RequestParam NotificationStatus status) {
        return ResponseEntity.ok(notificationService.updateStatus(id, status));
    }

    @PutMapping("/bulk-status")
    public ResponseEntity<Integer> bulkUpdate(
            @Valid @RequestBody BulkStatusUpdateRequest request) {
        int count = notificationService.bulkUpdateStatus(request);
        return ResponseEntity.ok(count);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        notificationService.deleteNotification(id);
        return ResponseEntity.ok().build();
    }
}
