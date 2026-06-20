package com.cts.safetydesk.service;

import java.time.LocalDate;
import java.util.List;

import com.cts.safetydesk.dto.request.FindingBatchRequest;
import com.cts.safetydesk.dto.request.FindingRequest;
import com.cts.safetydesk.dto.response.FindingResponse;
import com.cts.safetydesk.enums.FindingStatus;
import com.cts.safetydesk.enums.FindingType;
import com.cts.safetydesk.enums.RiskLevel;

public interface FindingService {

    FindingResponse createFinding(FindingRequest request);

    List<FindingResponse> createFindingsBatch(FindingBatchRequest request);

    FindingResponse getFindingById(Long findingId);

    List<FindingResponse> searchFindings(Long scheduleId, FindingType findingType, RiskLevel riskLevel,
                                         FindingStatus status, Long assignedToId,
                                         LocalDate fromDate, LocalDate toDate);

    FindingResponse updateFinding(Long findingId, FindingRequest request);

    FindingResponse updateStatus(Long findingId, FindingStatus newStatus);

    void deleteFinding(Long findingId);

    int markOverdueFindings();
}
