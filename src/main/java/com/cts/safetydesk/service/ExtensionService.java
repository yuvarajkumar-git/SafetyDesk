package com.cts.safetydesk.service;

import java.time.LocalDateTime;
import java.util.List;

import com.cts.safetydesk.dto.request.ExtensionDecisionRequest;
import com.cts.safetydesk.dto.request.ExtensionRequest;
import com.cts.safetydesk.dto.response.ExtensionResponse;
import com.cts.safetydesk.enums.ExtensionStatus;

public interface ExtensionService {

    ExtensionResponse requestExtension(ExtensionRequest request);

    ExtensionResponse getExtensionById(Long extensionId);

    List<ExtensionResponse> searchExtensions(Long permitId, ExtensionStatus status, Long requestedById,
                                             LocalDateTime fromDate, LocalDateTime toDate);

    List<ExtensionResponse> getByPermitId(Long permitId);

    List<ExtensionResponse> getByStatus(ExtensionStatus status);

    ExtensionResponse updateExtension(Long extensionId, ExtensionRequest request);

    ExtensionResponse approveExtension(Long extensionId, ExtensionDecisionRequest request);

    ExtensionResponse rejectExtension(Long extensionId, ExtensionDecisionRequest request);

    void deleteExtension(Long extensionId);
}
