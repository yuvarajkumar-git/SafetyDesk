package com.cts.safetydesk.mapper;

import org.springframework.stereotype.Component;

import com.cts.safetydesk.dto.request.ExtensionRequest;
import com.cts.safetydesk.dto.response.ExtensionResponse;
import com.cts.safetydesk.entity.PermitExtension;
import com.cts.safetydesk.entity.WorkPermit;
import com.cts.safetydesk.exception.ResourceNotFoundException;
import com.cts.safetydesk.repository.WorkPermitRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ExtensionMapper {

    private final WorkPermitRepository permitRepository;

    public PermitExtension toEntity(ExtensionRequest request) {
        WorkPermit permit = permitRepository.findById(request.getPermitId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Permit not found with id: " + request.getPermitId()));

        return PermitExtension.builder()
                .permit(permit)
                // requestedBy is set by the service from the authenticated user
                .newEndDateTime(request.getNewEndDateTime())
                .reason(request.getReason())
                // approvedBy and status are set by the service
                .build();
    }

    public ExtensionResponse toResponse(PermitExtension ext) {
        return ExtensionResponse.builder()
                .extensionId(ext.getExtensionId())
                .permitId(ext.getPermit() != null ? ext.getPermit().getPermitId() : null)
                .requestedById(ext.getRequestedBy() != null ? ext.getRequestedBy().getUserId() : null)
                .newEndDateTime(ext.getNewEndDateTime())
                .reason(ext.getReason())
                .approvedById(ext.getApprovedBy() != null ? ext.getApprovedBy().getUserId() : null)
                .status(ext.getStatus())
                .build();
    }
}
