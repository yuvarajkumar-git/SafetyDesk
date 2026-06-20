package com.cts.safetydesk.dto.response;

import java.time.LocalDate;

import com.cts.safetydesk.enums.ReferralStatus;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ReferralResponse {

    private Long referralId;
    private Long healthRecordId;
    private Long employeeId;
    private String referralReason;
    private String referredToSpeciality;
    private LocalDate referralDate;
    private String outcomeSummary;
    private ReferralStatus status;
}
