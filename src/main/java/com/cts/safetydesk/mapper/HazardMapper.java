package com.cts.safetydesk.mapper;

import java.time.LocalDate;

import org.springframework.stereotype.Component;

import com.cts.safetydesk.dto.request.HazardRequest;
import com.cts.safetydesk.dto.response.HazardResponse;
import com.cts.safetydesk.entity.HazardRecord;

@Component
public class HazardMapper {

    public HazardRecord toEntity(HazardRequest request) {
        return HazardRecord.builder()
                .siteId(request.getSiteId())
                .location(request.getLocation())
                .hazardType(request.getHazardType())
                .description(request.getDescription())
                // identifiedBy is set by the service from the authenticated user
                // Story 15: default IdentifiedDate to today if not provided
                .identifiedDate(request.getIdentifiedDate() != null
                        ? request.getIdentifiedDate() : LocalDate.now())
                .build();
    }

    public HazardResponse toResponse(HazardRecord hazard) {
        return HazardResponse.builder()
                .hazardId(hazard.getHazardId())
                .siteId(hazard.getSiteId())
                .location(hazard.getLocation())
                .hazardType(hazard.getHazardType())
                .description(hazard.getDescription())
                .identifiedById(hazard.getIdentifiedBy() != null ? hazard.getIdentifiedBy().getUserId() : null)
                .identifiedDate(hazard.getIdentifiedDate())
                .status(hazard.getStatus())
                .build();
    }
}
