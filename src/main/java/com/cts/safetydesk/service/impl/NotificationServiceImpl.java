package com.cts.safetydesk.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cts.safetydesk.dto.request.BulkStatusUpdateRequest;
import com.cts.safetydesk.dto.response.NotificationResponse;
import com.cts.safetydesk.entity.Notification;
import com.cts.safetydesk.entity.User;
import com.cts.safetydesk.enums.NotificationCategory;
import com.cts.safetydesk.enums.NotificationStatus;
import com.cts.safetydesk.exception.ResourceNotFoundException;
import com.cts.safetydesk.mapper.NotificationMapper;
import com.cts.safetydesk.repository.NotificationRepository;
import com.cts.safetydesk.repository.UserRepository;
import com.cts.safetydesk.repository.spec.NotificationSpecification;
import com.cts.safetydesk.service.AuditLogService;
import com.cts.safetydesk.service.NotificationService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final NotificationMapper notificationMapper;
    private final AuditLogService auditLogService;

    @Override
    @Transactional
    public NotificationResponse create(Long userId, String message, NotificationCategory category) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        Notification notification = Notification.builder()
                .user(user)
                .message(message)
                .category(category)
                .status(NotificationStatus.UNREAD) // always starts Unread
                .createdDate(LocalDateTime.now())
                .build();
        Notification saved = notificationRepository.save(notification);
        auditLogService.record(userId, "CREATE_NOTIFICATION", "Notification", saved.getNotificationId());
        log.info("Notification created: id={}, userId={}, category={}", saved.getNotificationId(), userId, category);
        return notificationMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationResponse> search(Long userId, NotificationCategory category,
                                             NotificationStatus status,
                                             LocalDateTime fromDate, LocalDateTime toDate) {
        var spec = NotificationSpecification.build(userId, category, status, fromDate, toDate);
        return notificationRepository.findAll(spec).stream()
                .map(notificationMapper::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public NotificationResponse updateStatus(Long notificationId, NotificationStatus status) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Notification not found with id: " + notificationId));
        notification.setStatus(status);
        Notification updated = notificationRepository.save(notification);
        log.info("Notification {} status updated to {}", notificationId, status);
        return notificationMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public int bulkUpdateStatus(BulkStatusUpdateRequest request) {
        List<Notification> notifications = notificationRepository.findByNotificationIdInAndUser_UserId(
                request.getNotificationIds(), request.getUserId());
        for (Notification n : notifications) {
            n.setStatus(request.getStatus());
            notificationRepository.save(n);
        }
        log.info("Bulk-updated {} notifications to {} for user {}",
                notifications.size(), request.getStatus(), request.getUserId());
        return notifications.size();
    }

    @Override
    @Transactional
    public void deleteNotification(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Notification not found with id: " + notificationId));
        notificationRepository.delete(notification);
    }

    @Override
    @Transactional(readOnly = true)
    public long unreadCount(Long userId) {
        return notificationRepository.countByUser_UserIdAndStatus(userId, NotificationStatus.UNREAD);
    }
}
