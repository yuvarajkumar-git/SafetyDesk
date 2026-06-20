package com.cts.safetydesk.dto.request;

import com.cts.safetydesk.enums.NotificationCategory;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Data;

/**
 * Payload to create an in-app notification (Story 24).
 */
@Data
public class NotificationRequest {

    @NotNull(message = "UserID is required")
    private Long userId;

    @NotBlank(message = "Message is required")
    private String message;

    @NotNull(message = "Category is required")
    private NotificationCategory category;
}
