package com.cts.safetydesk.config;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.cts.safetydesk.service.HealthRecordService;
import com.cts.safetydesk.service.InspectionService;
import com.cts.safetydesk.service.PermitService;
import com.cts.safetydesk.service.CorrectiveActionService;
import com.cts.safetydesk.service.FindingService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Periodically fires Story 24 time-based reminders and auto-status sweeps.
 * Disable by removing @EnableScheduling on the application class, or adjust
 * the fixedRate values. Times are in milliseconds.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationScheduler {

    private final PermitService permitService;
    private final InspectionService inspectionService;
    private final HealthRecordService healthRecordService;
    private final CorrectiveActionService correctiveActionService;
    private final FindingService findingService;

    // every 30 minutes: expire/miss sweeps + expiry/reminder notifications
    @Scheduled(fixedRate = 1_800_000)
    public void run() {
        log.debug("Running scheduled notification sweeps");
        permitService.markExpiredPermits();
        permitService.remindExpiringPermits(2);          // default 2h (Story 24)
        inspectionService.markMissedInspections();
        inspectionService.remindUpcomingInspections(1);  // ~24h ahead (Story 24 default)
        correctiveActionService.markOverdueActions();
        correctiveActionService.remindUpcomingActions(1);
        findingService.markOverdueFindings();
        healthRecordService.remindUpcomingAssessments(7);// 7 days (Story 24 default)
    }
}
