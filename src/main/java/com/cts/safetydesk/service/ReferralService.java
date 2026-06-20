package com.cts.safetydesk.service;

import java.time.LocalDate;
import java.util.List;

import com.cts.safetydesk.dto.request.ReferralOutcomeRequest;
import com.cts.safetydesk.dto.request.ReferralRequest;
import com.cts.safetydesk.dto.response.ReferralResponse;
import com.cts.safetydesk.enums.ReferralStatus;

public interface ReferralService {

    ReferralResponse createReferral(ReferralRequest request);

    ReferralResponse getReferralById(Long referralId);

    List<ReferralResponse> searchReferrals(Long employeeId, Long healthRecordId, ReferralStatus status,
                                           String referredToSpeciality, LocalDate fromDate, LocalDate toDate);

    ReferralResponse updateReferral(Long referralId, ReferralRequest request);

    ReferralResponse updateOutcome(Long referralId, ReferralOutcomeRequest request);

    void deleteReferral(Long referralId);
}
