package com.cts.safetydesk.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cts.safetydesk.dto.request.ExtensionDecisionRequest;
import com.cts.safetydesk.dto.request.ExtensionRequest;
import com.cts.safetydesk.dto.response.ExtensionResponse;
import com.cts.safetydesk.entity.PermitExtension;
import com.cts.safetydesk.entity.User;
import com.cts.safetydesk.entity.WorkPermit;
import com.cts.safetydesk.enums.ExtensionStatus;
import com.cts.safetydesk.enums.NotificationCategory;
import com.cts.safetydesk.enums.PermitStatus;
import com.cts.safetydesk.enums.Role;
import com.cts.safetydesk.exception.AccessForbiddenException;
import com.cts.safetydesk.exception.ConflictException;
import com.cts.safetydesk.exception.ResourceNotFoundException;
import com.cts.safetydesk.mapper.ExtensionMapper;
import com.cts.safetydesk.repository.PermitExtensionRepository;
import com.cts.safetydesk.repository.UserRepository;
import com.cts.safetydesk.repository.WorkPermitRepository;
import com.cts.safetydesk.security.CurrentUser;
import com.cts.safetydesk.service.AuditLogService;
import com.cts.safetydesk.service.ExtensionService;
import com.cts.safetydesk.service.NotificationRouter;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExtensionServiceImpl implements ExtensionService {

    private final PermitExtensionRepository extensionRepository;
    private final WorkPermitRepository permitRepository;
    private final UserRepository userRepository;
    private final ExtensionMapper extensionMapper;
    private final AuditLogService auditLogService;
    private final NotificationRouter notificationRouter;
    private final CurrentUser currentUser;

    private static final String ENTITY_TYPE = "PermitExtension";

    @Override
    @Transactional
    public ExtensionResponse requestExtension(ExtensionRequest request) {
        log.info("Requesting extension for permit {}", request.getPermitId());

        // Story 20: PermitID must reference an Active permit
        WorkPermit permit = permitRepository.findById(request.getPermitId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Permit not found with id: " + request.getPermitId()));
        if (permit.getStatus() != PermitStatus.ACTIVE) {
            throw new IllegalArgumentException(
                    "Extensions can only be requested for an Active permit. Current status: "
                            + permit.getStatus().getLabel());
        }

        if (!request.getNewEndDateTime().isAfter(permit.getEndDateTime())) {
            throw new IllegalArgumentException(
                    "NewEndDateTime must be later than the permit's current EndDateTime");
        }

        Long requestedById = currentUser.id();
        User requester = userRepository.findById(requestedById)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Requester (User) not found with id: " + requestedById));
        boolean requesterIsPermitWorker = permit.getIssuedTo() != null
                && requestedById.equals(permit.getIssuedTo().getUserId());
        boolean requesterIsPtwCoordinator = requester.getRole() == Role.PTW_COORDINATOR;
        if (!requesterIsPermitWorker && !requesterIsPtwCoordinator) {
            throw new AccessForbiddenException(
                    "Only the permit's issued-to worker or a PTW Coordinator can request an extension");
        }

        PermitExtension ext = extensionMapper.toEntity(request);
        ext.setRequestedBy(requester);
        ext.setStatus(ExtensionStatus.REQUESTED);

        PermitExtension saved = extensionRepository.save(ext);
        auditLogService.record(saved.getRequestedBy().getUserId(),
                "REQUEST_EXTENSION", ENTITY_TYPE, saved.getExtensionId());

        // Story 24: extension request submitted -> notify approver pool (PTW Coordinators at the permit's site)
        notificationRouter.notifyRoleAtSite(Role.PTW_COORDINATOR, permit.getSiteId(),
                "Permit extension requested for permit #" + permit.getPermitId()
                        + " (new end " + saved.getNewEndDateTime() + ")",
                NotificationCategory.PERMIT);

        log.info("Extension requested with id: {}", saved.getExtensionId());
        return extensionMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ExtensionResponse getExtensionById(Long extensionId) {
        return extensionMapper.toResponse(findOrThrow(extensionId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExtensionResponse> searchExtensions(Long permitId, ExtensionStatus status, Long requestedById,
                                                    LocalDateTime fromDate, LocalDateTime toDate) {
        return extensionRepository.findAll().stream()
                .filter(e -> permitId == null || e.getPermit().getPermitId().equals(permitId))
                .filter(e -> status == null || e.getStatus() == status)
                .filter(e -> requestedById == null || e.getRequestedBy().getUserId().equals(requestedById))
                .filter(e -> fromDate == null || !e.getNewEndDateTime().isBefore(fromDate))
                .filter(e -> toDate == null || !e.getNewEndDateTime().isAfter(toDate))
                .map(extensionMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExtensionResponse> getByPermitId(Long permitId) {
        return extensionRepository.findByPermit_PermitId(permitId).stream()
                .map(extensionMapper::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExtensionResponse> getByStatus(ExtensionStatus status) {
        return extensionRepository.findByStatus(status).stream()
                .map(extensionMapper::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ExtensionResponse updateExtension(Long extensionId, ExtensionRequest request) {
        PermitExtension ext = findOrThrow(extensionId);
        if (ext.getStatus() != ExtensionStatus.REQUESTED) {
            throw new IllegalArgumentException(
                    "Only a Requested extension can be updated. Current status: " + ext.getStatus().getLabel());
        }

        WorkPermit permit = permitRepository.findById(request.getPermitId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Permit not found with id: " + request.getPermitId()));
        if (permit.getStatus() != PermitStatus.ACTIVE) {
            throw new IllegalArgumentException(
                    "Extensions can only be linked to an Active permit. Current status: "
                            + permit.getStatus().getLabel());
        }
        if (!request.getNewEndDateTime().isAfter(permit.getEndDateTime())) {
            throw new IllegalArgumentException(
                    "NewEndDateTime must be later than the permit's current EndDateTime");
        }

        Long requestedById = currentUser.id();
        User requester = userRepository.findById(requestedById)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Requester (User) not found with id: " + requestedById));
        boolean requesterIsPermitWorker = permit.getIssuedTo() != null
                && requestedById.equals(permit.getIssuedTo().getUserId());
        boolean requesterIsPtwCoordinator = requester.getRole() == Role.PTW_COORDINATOR;
        if (!requesterIsPermitWorker && !requesterIsPtwCoordinator) {
            throw new AccessForbiddenException(
                    "Only the permit's issued-to worker or a PTW Coordinator can update an extension request");
        }

        ext.setPermit(permit);
        ext.setRequestedBy(requester);
        ext.setNewEndDateTime(request.getNewEndDateTime());
        ext.setReason(request.getReason());

        PermitExtension updated = extensionRepository.save(ext);
        auditLogService.record(currentUser.id(), "UPDATE_EXTENSION", ENTITY_TYPE, updated.getExtensionId());
        return extensionMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public ExtensionResponse approveExtension(Long extensionId, ExtensionDecisionRequest request) {
        log.info("Approving extension {}", extensionId);
        PermitExtension ext = findOrThrow(extensionId);
        if (ext.getStatus() != ExtensionStatus.REQUESTED) {
            throw new IllegalArgumentException(
                    "Only a Requested extension can be approved. Current status: " + ext.getStatus().getLabel());
        }

        User approver = userRepository.findById(request.getApprovedById())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Approver (User) not found with id: " + request.getApprovedById()));
        if (request.getApprovedById().equals(ext.getRequestedBy().getUserId())) {
            throw new IllegalArgumentException(
                    "ApprovedByID must differ from RequestedByID (separation of duties)");
        }
        if (approver.getRole() != Role.PTW_COORDINATOR && approver.getRole() != Role.SAFETY_OFFICER) {
            throw new IllegalArgumentException(
                    "Extension approver must be a PTWCoordinator or SafetyOfficer. User "
                            + request.getApprovedById() + " has role " + approver.getRole().getLabel());
        }

        WorkPermit permit = ext.getPermit();

        // Story 20: re-run conflict detection for the EXTENDED window, excluding this permit itself
        List<WorkPermit> conflicts = permitRepository.findConflictingPermits(
                permit.getWorkLocation(), PermitStatus.ACTIVE,
                permit.getStartDateTime(), ext.getNewEndDateTime(), permit.getPermitId());
        if (!conflicts.isEmpty()) {
            notificationRouter.notifyRoleAtSite(Role.PTW_COORDINATOR, permit.getSiteId(),
                    "Extension conflict for permit #" + permit.getPermitId()
                            + " (conflicts with active permit #" + conflicts.get(0).getPermitId() + ")",
                    NotificationCategory.PERMIT);
            throw new ConflictException(
                    "Extended time window conflicts with active permit " + conflicts.get(0).getPermitId()
                            + " at location '" + permit.getWorkLocation() + "'");
        }

        ext.setApprovedBy(approver);
        ext.setStatus(ExtensionStatus.APPROVED);
        PermitExtension savedExt = extensionRepository.save(ext);

        permit.setEndDateTime(ext.getNewEndDateTime());
        permitRepository.save(permit);

        auditLogService.record(request.getApprovedById(), "APPROVE_EXTENSION", ENTITY_TYPE, savedExt.getExtensionId());
        auditLogService.record(request.getApprovedById(), "UPDATE_PERMIT_END_TIME", "WorkPermit", permit.getPermitId());

        log.info("Extension {} approved; permit {} end time updated", extensionId, permit.getPermitId());
        return extensionMapper.toResponse(savedExt);
    }

    @Override
    @Transactional
    public ExtensionResponse rejectExtension(Long extensionId, ExtensionDecisionRequest request) {
        log.info("Rejecting extension {}", extensionId);
        PermitExtension ext = findOrThrow(extensionId);
        if (ext.getStatus() != ExtensionStatus.REQUESTED) {
            throw new IllegalArgumentException(
                    "Only a Requested extension can be rejected. Current status: " + ext.getStatus().getLabel());
        }

        User approver = userRepository.findById(request.getApprovedById())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Approver (User) not found with id: " + request.getApprovedById()));

        ext.setApprovedBy(approver);
        ext.setStatus(ExtensionStatus.REJECTED);
        PermitExtension saved = extensionRepository.save(ext);
        auditLogService.record(request.getApprovedById(), "REJECT_EXTENSION", ENTITY_TYPE, saved.getExtensionId());
        return extensionMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void deleteExtension(Long extensionId) {
        PermitExtension ext = findOrThrow(extensionId);
        if (ext.getStatus() != ExtensionStatus.REQUESTED) {
            throw new IllegalArgumentException(
                    "Only a Requested extension can be deleted. Current status: " + ext.getStatus().getLabel());
        }
        boolean requester = ext.getRequestedBy() != null
                && currentUser.id().equals(ext.getRequestedBy().getUserId());
        if (!requester && !currentUser.hasAnyRole(Role.PTW_COORDINATOR, Role.SAFETY_OFFICER, Role.ADMIN)) {
            throw new AccessForbiddenException(
                    "Only the requester, a PTW Coordinator, or a Safety Officer can delete an extension request");
        }
        extensionRepository.delete(ext);
        auditLogService.record(currentUser.id(), "DELETE_EXTENSION", ENTITY_TYPE, extensionId);
    }

    private PermitExtension findOrThrow(Long extensionId) {
        return extensionRepository.findById(extensionId)
                .orElseThrow(() -> new ResourceNotFoundException("Extension not found with id: " + extensionId));
    }
}
