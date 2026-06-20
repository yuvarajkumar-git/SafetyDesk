package com.cts.safetydesk.mapper;

import org.springframework.stereotype.Component;

import com.cts.safetydesk.dto.response.NotificationResponse;
import com.cts.safetydesk.entity.Notification;

@Component
public class NotificationMapper {

    public NotificationResponse toResponse(Notification n) {
        return NotificationResponse.builder()
                .notificationId(n.getNotificationId())
                .userId(n.getUser() != null ? n.getUser().getUserId() : null)
                .message(n.getMessage())
                .category(n.getCategory())
                .status(n.getStatus())
                .createdDate(n.getCreatedDate())
                .build();
    }
}