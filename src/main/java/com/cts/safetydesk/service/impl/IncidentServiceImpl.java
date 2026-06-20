package com.cts.safetydesk.service.impl;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cts.safetydesk.dto.request.IncidentRequest;
import com.cts.safetydesk.dto.request.InvestigatorAssignmentRequest;
import com.cts.safetydesk.dto.response.IncidentResponse;
import com.cts.safetydesk.entity.IncidentReport;
import com.cts.safetydesk.entity.User;
import com.cts.safetydesk.enums.IncidentStatus;
import com.cts.safetydesk.enums.IncidentType;
import com.cts.safetydesk.enums.NotificationCategory;
import com.cts.safetydesk.enums.Role;
import com.cts.safetydesk.enums.Severity;
import com.cts.safetydesk.exception.ResourceNotFoundException;
import com.cts.safetydesk.mapper.IncidentMapper;
import com.cts.safetydesk.repository.IncidentReportRepository;
import com.cts.safetydesk.repository.UserRepository;
import com.cts.safetydesk.repository.spec.IncidentSpecification;
import com.cts.safetydesk.security.CurrentUser;
import com.cts.safetydesk.service.AuditLogService;
import com.cts.safetydesk.service.IncidentService;
import com.cts.safetydesk.service.NotificationRouter;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class IncidentServiceImpl implements IncidentService {

    private final IncidentReportRepository incidentRepository;
    private final UserRepository userRepository;
    private final IncidentMapper incidentMapper;
    private final AuditLogService auditLogService;
    private final CurrentUser currentUser;
    private final NotificationRouter notificationRouter;

    private static final String ENTITY_TYPE = "IncidentReport";

    @Override
    @Transactional
    public IncidentResponse createIncident(IncidentRequest request) {
        // Story 12: ReportedByID comes from the authenticated user, not the request body
        Long reporterId = currentUser.id();
        log.info("Creating incident reported by authenticated user: {}", reporterId);

        IncidentReport incident = incidentMapper.toEntity(request);

        // Attach the authenticated user as ReportedByID.
        User reporter = userRepository.findById(reporterId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + reporterId));
        incident.setReportedBy(reporter);
        incident.setStatus(IncidentStatus.REPORTED);

        IncidentReport saved = incidentRepository.save(incident);
        auditLogService.record(reporterId, "CREATE_INCIDENT", ENTITY_TYPE, saved.getIncidentId());

        // Story 24: new incident -> notify Safety Officers at the incident's site
        notificationRouter.notifyRoleAtSite(Role.SAFETY_OFFICER, saved.getSiteId(),
                "New incident reported (#" + saved.getIncidentId() + ", " + saved.getIncidentType().getLabel()
                        + ") at site " + saved.getSiteId(),
                NotificationCategory.INCIDENT);

        // Story 24: Serious/Fatal -> escalate to EHS Manager
        if (saved.getSeverity() == Severity.SERIOUS || saved.getSeverity() == Severity.FATAL) {
            notificationRouter.notifyRole(Role.EHS_MANAGER,
                    "ESCALATION: " + saved.getSeverity().getLabel() + " incident #" + saved.getIncidentId()
                            + " reported at site " + saved.getSiteId(),
                    NotificationCategory.INCIDENT);
        }

        log.info("Incident created with id: {}", saved.getIncidentId());
        return incidentMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public IncidentResponse getIncidentById(Long incidentId) {
        return incidentMapper.toResponse(findIncidentOrThrow(incidentId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<IncidentResponse> searchIncidents(Long siteId, IncidentType type, Severity severity,
                                                  IncidentStatus status, Long reportedById,
                                                  Long assignedInvestigatorId,
                                                  LocalDate fromDate, LocalDate toDate) {
        log.info("Searching incidents with filters");
        var spec = IncidentSpecification.build(
                siteId, type, severity, status, reportedById, assignedInvestigatorId, fromDate, toDate);
        return incidentRepository.findAll(spec).stream()
                .map(incidentMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public IncidentResponse assignInvestigator(Long incidentId, InvestigatorAssignmentRequest request) {
        log.info("Assigning investigator {} to incident {}", request.getAssignedInvestigatorId(), incidentId);

        IncidentReport incident = findIncidentOrThrow(incidentId);

        User investigator = userRepository.findById(request.getAssignedInvestigatorId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Investigator (User) not found with id: " + request.getAssignedInvestigatorId()));

        if (incident.getStatus() != IncidentStatus.REPORTED) {
            throw new IllegalArgumentException(
                    "Investigator can only be assigned when status is Reported. Current status: "
                            + incident.getStatus().getLabel());
        }

        incident.setAssignedInvestigator(investigator);
        incident.setStatus(IncidentStatus.UNDER_INVESTIGATION);
        IncidentReport updated = incidentRepository.save(incident);

        auditLogService.record(currentUser.id(),
                "ASSIGN_INVESTIGATOR", ENTITY_TYPE, updated.getIncidentId());

        // Story 24: investigation assigned -> notify the assigned investigator
        notificationRouter.notifyUser(updated.getAssignedInvestigator().getUserId(),
                "You have been assigned as investigator for incident #" + updated.getIncidentId(),
                NotificationCategory.INCIDENT);

        log.info("Investigator assigned; incident {} now UnderInvestigation", incidentId);
        return incidentMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public IncidentResponse updateStatus(Long incidentId, IncidentStatus newStatus) {
        log.info("Updating incident {} status to {}", incidentId, newStatus);

        IncidentReport incident = findIncidentOrThrow(incidentId);
        validateTransition(incident.getStatus(), newStatus);

        incident.setStatus(newStatus);
        IncidentReport updated = incidentRepository.save(incident);

        auditLogService.record(currentUser.id(),
                "UPDATE_INCIDENT_STATUS_" + newStatus.name(), ENTITY_TYPE, updated.getIncidentId());

        return incidentMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public IncidentResponse updateIncident(Long incidentId, IncidentRequest request) {
        log.info("Updating incident {}", incidentId);
        IncidentReport incident = findIncidentOrThrow(incidentId);

        if (request.getIncidentDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("IncidentDate cannot be in the future");
        }

        incident.setSiteId(request.getSiteId());
        incident.setIncidentDate(request.getIncidentDate());
        incident.setIncidentType(request.getIncidentType());
        incident.setDescription(request.getDescription());
        incident.setLocation(request.getLocation());
        incident.setInjuredPersonName(request.getInjuredPersonName());
        incident.setSeverity(request.getSeverity());

        IncidentReport updated = incidentRepository.save(incident);
        auditLogService.record(currentUser.id(), "UPDATE_INCIDENT", ENTITY_TYPE, updated.getIncidentId());
        return incidentMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public void deleteIncident(Long incidentId) {
        IncidentReport incident = findIncidentOrThrow(incidentId);
        incidentRepository.delete(incident);
        auditLogService.record(currentUser.id(), "DELETE_INCIDENT", ENTITY_TYPE, incidentId);
    }

    private void validateTransition(IncidentStatus current, IncidentStatus next) {
        boolean ok = switch (current) {
            case REPORTED -> next == IncidentStatus.UNDER_INVESTIGATION;
            case UNDER_INVESTIGATION -> next == IncidentStatus.CAPA_ASSIGNED || next == IncidentStatus.CLOSED;
            case CAPA_ASSIGNED -> next == IncidentStatus.CLOSED;
            case CLOSED -> false;
        };
        if (!ok) {
            throw new IllegalArgumentException(
                    "Invalid status transition from " + current.getLabel() + " to " + next.getLabel());
        }
    }

    private IncidentReport findIncidentOrThrow(Long incidentId) {
        return incidentRepository.findById(incidentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Incident not found with id: " + incidentId));
    }
}
