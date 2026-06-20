package com.cts.safetydesk.service.impl;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cts.safetydesk.dto.request.CorrectiveActionBatchRequest;
import com.cts.safetydesk.dto.request.CorrectiveActionRequest;
import com.cts.safetydesk.dto.response.CorrectiveActionResponse;
import com.cts.safetydesk.entity.CorrectiveAction;
import com.cts.safetydesk.entity.User;
import com.cts.safetydesk.enums.CorrectiveActionStatus;
import com.cts.safetydesk.enums.NotificationCategory;
import com.cts.safetydesk.enums.Role;
import com.cts.safetydesk.exception.ResourceNotFoundException;
import com.cts.safetydesk.mapper.CorrectiveActionMapper;
import com.cts.safetydesk.repository.CorrectiveActionRepository;
import com.cts.safetydesk.repository.UserRepository;
import com.cts.safetydesk.security.CurrentUser;
import com.cts.safetydesk.service.AuditLogService;
import com.cts.safetydesk.service.CorrectiveActionService;
import com.cts.safetydesk.service.NotificationRouter;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class CorrectiveActionServiceImpl implements CorrectiveActionService {

    private final CorrectiveActionRepository actionRepository;
    private final UserRepository userRepository;
    private final CorrectiveActionMapper actionMapper;
    private final AuditLogService auditLogService;
    private final NotificationRouter notificationRouter;
    private final CurrentUser currentUser;

    private static final String ENTITY_TYPE = "CorrectiveAction";

    @Override
    @Transactional
    public CorrectiveActionResponse createAction(CorrectiveActionRequest request) {
        log.info("Creating corrective action for incident: {}", request.getIncidentId());
        CorrectiveAction saved = persistNewAction(request);
        return actionMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public List<CorrectiveActionResponse> createActionsBatch(CorrectiveActionBatchRequest request) {
        log.info("Batch-creating {} corrective actions", request.getActions().size());
        List<CorrectiveActionResponse> created = new ArrayList<>();
        for (CorrectiveActionRequest item : request.getActions()) {
            created.add(actionMapper.toResponse(persistNewAction(item)));
        }
        return created;
    }

    private CorrectiveAction persistNewAction(CorrectiveActionRequest request) {
        // Existence of incident + assignee is validated inside the mapper (loads or throws)
        CorrectiveAction action = actionMapper.toEntity(request);
        action.setStatus(CorrectiveActionStatus.OPEN);
        CorrectiveAction saved = actionRepository.save(action);
        auditLogService.record(saved.getAssignedTo().getUserId(),
                "CREATE_CORRECTIVE_ACTION", ENTITY_TYPE, saved.getActionId());
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public CorrectiveActionResponse getActionById(Long actionId) {
        return actionMapper.toResponse(findOrThrow(actionId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CorrectiveActionResponse> searchActions(Long incidentId, Long assignedToId,
                                                        CorrectiveActionStatus status,
                                                        LocalDate fromDate, LocalDate toDate,
                                                        Boolean overdue) {
        LocalDate today = LocalDate.now();
        return actionRepository.findAll().stream()
                .filter(a -> incidentId == null || a.getIncident().getIncidentId().equals(incidentId))
                .filter(a -> assignedToId == null || a.getAssignedTo().getUserId().equals(assignedToId))
                .filter(a -> status == null || a.getStatus() == status)
                .filter(a -> fromDate == null || !a.getDueDate().isBefore(fromDate))
                .filter(a -> toDate == null || !a.getDueDate().isAfter(toDate))
                .filter(a -> overdue == null || isOverdueMatch(a, today, overdue))
                .map(actionMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CorrectiveActionResponse> getByIncidentId(Long incidentId) {
        return actionRepository.findByIncident_IncidentId(incidentId).stream()
                .map(actionMapper::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CorrectiveActionResponse> getByStatus(CorrectiveActionStatus status) {
        return actionRepository.findByStatus(status).stream()
                .map(actionMapper::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public CorrectiveActionResponse updateStatus(Long actionId, CorrectiveActionStatus newStatus, Long verifiedById) {
        log.info("Updating corrective action {} to {}", actionId, newStatus);
        CorrectiveAction action = findOrThrow(actionId);
        validateTransition(action.getStatus(), newStatus);

        if (newStatus == CorrectiveActionStatus.COMPLETED) {
            action.setClosedDate(LocalDate.now());
        }

        if (newStatus == CorrectiveActionStatus.VERIFIED) {
            if (verifiedById == null) {
                throw new IllegalArgumentException("VerifiedByID is required to verify a corrective action");
            }
            User verifier = userRepository.findById(verifiedById)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Verifier (User) not found with id: " + verifiedById));
            // Story 14: separation of duties - verifier must differ from assignee
            if (verifiedById.equals(action.getAssignedTo().getUserId())) {
                throw new IllegalArgumentException(
                        "VerifiedByID must be different from AssignedToID (separation of duties)");
            }
            action.setVerifiedBy(verifier);
        }

        action.setStatus(newStatus);
        CorrectiveAction updated = actionRepository.save(action);
        auditLogService.record(updated.getAssignedTo().getUserId(),
                "UPDATE_CORRECTIVE_ACTION_STATUS_" + newStatus.name(), ENTITY_TYPE, updated.getActionId());
        return actionMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public CorrectiveActionResponse updateAction(Long actionId, CorrectiveActionRequest request) {
        CorrectiveAction action = findOrThrow(actionId);
        CorrectiveAction updatedFields = actionMapper.toEntity(request);

        if (action.getVerifiedBy() != null
                && action.getVerifiedBy().getUserId().equals(updatedFields.getAssignedTo().getUserId())) {
            throw new IllegalArgumentException(
                    "AssignedToID must be different from VerifiedByID (separation of duties)");
        }

        action.setIncident(updatedFields.getIncident());
        action.setDescription(updatedFields.getDescription());
        action.setAssignedTo(updatedFields.getAssignedTo());
        action.setDueDate(updatedFields.getDueDate());

        CorrectiveAction updated = actionRepository.save(action);
        auditLogService.record(currentUser.id(), "UPDATE_CORRECTIVE_ACTION", ENTITY_TYPE, updated.getActionId());
        return actionMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public void deleteAction(Long actionId) {
        CorrectiveAction action = findOrThrow(actionId);
        actionRepository.delete(action);
        auditLogService.record(currentUser.id(), "DELETE_CORRECTIVE_ACTION", ENTITY_TYPE, actionId);
    }

    @Override
    @Transactional
    public int markOverdueActions() {
        List<CorrectiveAction> overdue = actionRepository.findByDueDateBeforeAndStatusNotIn(
                LocalDate.now(),
                List.of(CorrectiveActionStatus.COMPLETED, CorrectiveActionStatus.VERIFIED,
                        CorrectiveActionStatus.OVERDUE));
        for (CorrectiveAction action : overdue) {
            action.setStatus(CorrectiveActionStatus.OVERDUE);
            actionRepository.save(action);
            auditLogService.record(action.getAssignedTo().getUserId(),
                    "CORRECTIVE_ACTION_OVERDUE", ENTITY_TYPE, action.getActionId());

            // Story 14/24: overdue corrective action -> escalate to EHS Manager (CAPA)
            notificationRouter.notifyRole(Role.EHS_MANAGER,
                    "CAPA overdue: corrective action #" + action.getActionId()
                            + " for incident " + action.getIncident().getIncidentId()
                            + " (due " + action.getDueDate() + ")",
                    NotificationCategory.CAPA);
        }
        log.info("Marked {} corrective actions as Overdue", overdue.size());
        return overdue.size();
    }

    @Override
    @Transactional
    public int remindUpcomingActions(int withinDays) {
        LocalDate today = LocalDate.now();
        LocalDate threshold = today.plusDays(withinDays);
        List<CorrectiveAction> upcoming = actionRepository.findByDueDateBetweenAndStatusNotIn(
                today,
                threshold,
                List.of(CorrectiveActionStatus.COMPLETED,
                        CorrectiveActionStatus.VERIFIED,
                        CorrectiveActionStatus.OVERDUE));
        for (CorrectiveAction action : upcoming) {
            notificationRouter.notifyUser(action.getAssignedTo().getUserId(),
                    "CAPA reminder: corrective action #" + action.getActionId()
                            + " is due on " + action.getDueDate(),
                    NotificationCategory.CAPA);
        }
        log.info("Sent {} corrective action due-date reminders", upcoming.size());
        return upcoming.size();
    }

    private void validateTransition(CorrectiveActionStatus current, CorrectiveActionStatus next) {
        boolean ok = switch (current) {
            case OPEN -> next == CorrectiveActionStatus.IN_PROGRESS;
            case IN_PROGRESS -> next == CorrectiveActionStatus.COMPLETED;
            case COMPLETED -> next == CorrectiveActionStatus.VERIFIED;
            case OVERDUE -> next == CorrectiveActionStatus.IN_PROGRESS || next == CorrectiveActionStatus.COMPLETED;
            case VERIFIED -> false;
        };
        if (!ok) {
            throw new IllegalArgumentException(
                    "Invalid corrective action transition from " + current.getLabel() + " to " + next.getLabel());
        }
    }

    private boolean isOverdueMatch(CorrectiveAction action, LocalDate today, boolean overdue) {
        boolean isOverdue = action.getStatus() == CorrectiveActionStatus.OVERDUE
                || (action.getDueDate().isBefore(today)
                        && action.getStatus() != CorrectiveActionStatus.COMPLETED
                        && action.getStatus() != CorrectiveActionStatus.VERIFIED);
        return overdue == isOverdue;
    }

    private CorrectiveAction findOrThrow(Long actionId) {
        return actionRepository.findById(actionId)
                .orElseThrow(() -> new ResourceNotFoundException("Corrective action not found with id: " + actionId));
    }
}
