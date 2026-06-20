package com.cts.safetydesk.mapper;

import org.springframework.stereotype.Component;

import com.cts.safetydesk.dto.request.IncidentRequest;
import com.cts.safetydesk.dto.response.IncidentResponse;
import com.cts.safetydesk.entity.IncidentReport;

@Component
public class IncidentMapper {

    public IncidentReport toEntity(IncidentRequest request) {
        return IncidentReport.builder()
                .siteId(request.getSiteId())
                .incidentDate(request.getIncidentDate())
                .incidentType(request.getIncidentType())
                .description(request.getDescription())
                .location(request.getLocation())
                .injuredPersonName(request.getInjuredPersonName())
                .severity(request.getSeverity())
                // reportedBy, status and assignedInvestigator are set by the service
                .build();
    }

    public IncidentResponse toResponse(IncidentReport incident) {
        return IncidentResponse.builder()
                .incidentId(incident.getIncidentId())
                .reportedById(incident.getReportedBy() != null ? incident.getReportedBy().getUserId() : null)
                .siteId(incident.getSiteId())
                .incidentDate(incident.getIncidentDate())
                .incidentType(incident.getIncidentType())
                .description(incident.getDescription())
                .location(incident.getLocation())
                .injuredPersonName(incident.getInjuredPersonName())
                .severity(incident.getSeverity())
                .assignedInvestigatorId(incident.getAssignedInvestigator() != null
                        ? incident.getAssignedInvestigator().getUserId() : null)
                .status(incident.getStatus())
                .build();
    }
}
