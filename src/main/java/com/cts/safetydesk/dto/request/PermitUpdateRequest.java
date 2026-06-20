package com.cts.safetydesk.dto.request;

import java.time.LocalDateTime;

import com.cts.safetydesk.enums.PermitType;

import lombok.Data;

/**
 * Payload to fill in / update a Draft permit's details (Story 19),
 * notably the mandatory-before-approval fields. All optional.
 */
@Data
public class PermitUpdateRequest {

    private PermitType permitType;
    private Long issuedToId;
    private Long siteId;
    private String workLocation;
    private String workDescription;
    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;
    private String hazardsIdentified;
    private String controlMeasures;
}
