package com.cts.safetydesk.dto.response;

import java.time.LocalDateTime;

import com.cts.safetydesk.enums.PermitStatus;
import com.cts.safetydesk.enums.PermitType;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PermitResponse {

    private Long permitId;
    private PermitType permitType;
    private Long issuedToId;
    private Long siteId;
    private String workLocation;
    private String workDescription;
    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;
    private String hazardsIdentified;
    private String controlMeasures;
    private Long approvedById;
    private PermitStatus status;
}
