package com.cts.safetydesk.service;

import java.time.LocalDate;
import java.util.List;

import com.cts.safetydesk.dto.request.IncidentRequest;
import com.cts.safetydesk.dto.request.InvestigatorAssignmentRequest;
import com.cts.safetydesk.dto.response.IncidentResponse;
import com.cts.safetydesk.enums.IncidentStatus;
import com.cts.safetydesk.enums.IncidentType;
import com.cts.safetydesk.enums.Severity;

public interface IncidentService {
	

    IncidentResponse createIncident(IncidentRequest request);

    IncidentResponse getIncidentById(Long incidentId);

    List<IncidentResponse> searchIncidents(Long siteId, IncidentType type, Severity severity,
                                           IncidentStatus status, Long reportedById,
                                           Long assignedInvestigatorId,
                                           LocalDate fromDate, LocalDate toDate);

    IncidentResponse assignInvestigator(Long incidentId, InvestigatorAssignmentRequest request);

    IncidentResponse updateStatus(Long incidentId, IncidentStatus newStatus);

    IncidentResponse updateIncident(Long incidentId, IncidentRequest request);

    void deleteIncident(Long incidentId);
}
