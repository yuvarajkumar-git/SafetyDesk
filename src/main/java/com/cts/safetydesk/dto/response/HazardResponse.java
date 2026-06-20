package com.cts.safetydesk.dto.response;

import java.time.LocalDate;

import com.cts.safetydesk.enums.HazardStatus;
import com.cts.safetydesk.enums.HazardType;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class HazardResponse {

    private Long hazardId;
    private Long siteId;
    private String location;
    private HazardType hazardType;
    private String description;
    private Long identifiedById;
    private LocalDate identifiedDate;
    private HazardStatus status;
}
