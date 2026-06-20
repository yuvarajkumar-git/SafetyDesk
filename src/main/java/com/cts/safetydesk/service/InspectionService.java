package com.cts.safetydesk.service;

import java.time.LocalDate;
import java.util.List;

import com.cts.safetydesk.dto.request.InspectionRequest;
import com.cts.safetydesk.dto.request.RecurringInspectionRequest;
import com.cts.safetydesk.dto.response.InspectionResponse;
import com.cts.safetydesk.enums.InspectionStatus;
import com.cts.safetydesk.enums.InspectionType;

public interface InspectionService {

    InspectionResponse scheduleInspection(InspectionRequest request);

    List<InspectionResponse> scheduleRecurring(RecurringInspectionRequest request);

    InspectionResponse getInspectionById(Long scheduleId);

    List<InspectionResponse> searchInspections(Long siteId, InspectionType inspectionType,
                                               Long assignedOfficerId, InspectionStatus status,
                                               LocalDate fromDate, LocalDate toDate);

    InspectionResponse updateInspection(Long scheduleId, InspectionRequest request);

    InspectionResponse updateStatus(Long scheduleId, InspectionStatus newStatus);

    void deleteInspection(Long scheduleId);

    int markMissedInspections();

    int remindUpcomingInspections(int withinDays);
}
