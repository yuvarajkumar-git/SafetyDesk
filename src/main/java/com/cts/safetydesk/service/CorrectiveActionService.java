package com.cts.safetydesk.service;

import java.time.LocalDate;
import java.util.List;

import com.cts.safetydesk.dto.request.CorrectiveActionBatchRequest;
import com.cts.safetydesk.dto.request.CorrectiveActionRequest;
import com.cts.safetydesk.dto.response.CorrectiveActionResponse;
import com.cts.safetydesk.enums.CorrectiveActionStatus;

public interface CorrectiveActionService {

    CorrectiveActionResponse createAction(CorrectiveActionRequest request);

    List<CorrectiveActionResponse> createActionsBatch(CorrectiveActionBatchRequest request);

    CorrectiveActionResponse getActionById(Long actionId);

    List<CorrectiveActionResponse> searchActions(Long incidentId, Long assignedToId,
                                                  CorrectiveActionStatus status,
                                                  LocalDate fromDate, LocalDate toDate,
                                                  Boolean overdue);

    List<CorrectiveActionResponse> getByIncidentId(Long incidentId);

    List<CorrectiveActionResponse> getByStatus(CorrectiveActionStatus status);

    CorrectiveActionResponse updateStatus(Long actionId, CorrectiveActionStatus newStatus, Long verifiedById);

    CorrectiveActionResponse updateAction(Long actionId, CorrectiveActionRequest request);

    void deleteAction(Long actionId);

    int markOverdueActions(); // returns how many were flagged

    int remindUpcomingActions(int withinDays);
}
