package com.cts.safetydesk.service;

import java.time.LocalDateTime;
import java.util.List;

import com.cts.safetydesk.dto.request.BulkStatusUpdateRequest;
import com.cts.safetydesk.dto.response.NotificationResponse;
import com.cts.safetydesk.enums.NotificationCategory;
import com.cts.safetydesk.enums.NotificationStatus;

public interface NotificationService {

    // Reusable trigger method called by other modules to raise a notification.
    NotificationResponse create(Long userId, String message, NotificationCategory category);

    List<NotificationResponse> search(Long userId, NotificationCategory category,
                                      NotificationStatus status,
                                      LocalDateTime fromDate, LocalDateTime toDate);

    NotificationResponse updateStatus(Long notificationId, NotificationStatus status);

    int bulkUpdateStatus(BulkStatusUpdateRequest request);

    void deleteNotification(Long notificationId);

    long unreadCount(Long userId);
}
