package com.cts.safetydesk;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultMatcher;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import com.cts.safetydesk.entity.User;
import com.cts.safetydesk.enums.Role;
import com.cts.safetydesk.enums.UserStatus;
import com.cts.safetydesk.repository.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class EndpointSmokeTests {

    private static final String PASSWORD = "Password123!";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    private final String runId = Long.toString(System.currentTimeMillis());
    private final Long siteId = 100_000L + (System.currentTimeMillis() % 100_000L);
    private final Long departmentId = siteId + 10L;

    @Test
    void everyStoryEndpointWorksThroughHttpLayer() throws Exception {
        TestUsers users = seedUsers();

        Tokens admin = login(users.admin());
        Tokens ehs = login(users.ehs());
        Tokens compliance = login(users.compliance());
        Tokens safety = login(users.safety());
        Tokens ptw = login(users.ptw());
        Tokens nurse = login(users.nurse());
        Tokens employee = login(users.employee());

        JsonNode refreshed = postOk("/api/auth/refresh", null, body("refreshToken", admin.refreshToken()));
        assertTrue(refreshed.hasNonNull("accessToken"));

        ok(get("/v3/api-docs"), null);

        Long managedUserId = userEndpoints(admin.accessToken());

        Long incidentId = incidentEndpoints(employee.accessToken(), safety.accessToken(), users.safety());
        Long investigationId = investigationEndpoints(safety.accessToken(), incidentId, users.safety());
        Long[] actionIds = correctiveActionEndpoints(safety.accessToken(), incidentId, users.employee(), users.ehs());

        Long hazardId = hazardEndpoints(employee.accessToken(), safety.accessToken());
        Long assessmentId = riskAssessmentEndpoints(safety.accessToken(), hazardId);

        Long scheduleId = inspectionEndpoints(safety.accessToken(), users.safety());
        Long[] findingIds = findingEndpoints(safety.accessToken(), scheduleId, users.employee());

        PermitFlow permitFlow = permitEndpoints(ptw.accessToken(), safety.accessToken(), users.employee(), users.safety());
        extensionEndpoints(employee.accessToken(), ptw.accessToken(), safety.accessToken(), permitFlow.activePermitId(),
                permitFlow.currentEndDateTime(), users.safety());

        Long healthRecordId = healthRecordEndpoints(nurse.accessToken(), users.employee(), users.nurse());
        Long referralId = referralEndpoints(nurse.accessToken(), healthRecordId, users.employee());

        Long notificationId = notificationEndpoints(admin.accessToken(), users.employee());

        Long reportId = analyticsEndpoints(ehs.accessToken());
        auditEndpoints(compliance.accessToken());

        deleteOk("/api/notifications/" + notificationId, admin.accessToken());
        deleteOk("/api/referrals/" + referralId, nurse.accessToken());
        deleteOk("/api/health-records/" + healthRecordId, nurse.accessToken());
        deleteOk("/api/permits/" + permitFlow.draftPermitId(), ptw.accessToken());
        deleteOk("/api/findings/" + findingIds[0], safety.accessToken());
        deleteOk("/api/findings/" + findingIds[1], safety.accessToken());
        deleteOk("/api/inspections/" + scheduleId, safety.accessToken());
        deleteOk("/api/risk-assessments/" + assessmentId, safety.accessToken());
        deleteOk("/api/hazards/" + hazardId, safety.accessToken());
        deleteOk("/api/corrective-actions/" + actionIds[0], safety.accessToken());
        deleteOk("/api/corrective-actions/" + actionIds[1], safety.accessToken());
        deleteOk("/api/investigations/" + investigationId, safety.accessToken());
        deleteOk("/api/incidents/" + incidentId, safety.accessToken());
        deleteOk("/api/analytics/reports/" + reportId, ehs.accessToken());
        deleteOk("/api/users/" + managedUserId, admin.accessToken());
    }

    private Long userEndpoints(String adminToken) throws Exception {
        JsonNode created = postCreated("/api/users", adminToken, userRequest("Managed User", "Employee", "managed"));
        Long userId = id(created, "userId");

        getOk("/api/users/" + userId, adminToken);
        getOk("/api/users", adminToken);
        putOk("/api/users/" + userId, adminToken, body(
                "name", "Managed User Updated",
                "role", "Employee",
                "email", email("managed-updated"),
                "phone", phone("99"),
                "siteId", siteId,
                "departmentId", departmentId,
                "status", "Active"));

        return userId;
    }

    private Long incidentEndpoints(String employeeToken, String safetyToken, User safetyOfficer) throws Exception {
        JsonNode incident = postCreated("/api/incidents", employeeToken, incidentRequest("Process bay"));
        Long incidentId = id(incident, "incidentId");

        getOk("/api/incidents/" + incidentId, employeeToken);
        ok(get("/api/incidents")
                .param("siteId", siteId.toString())
                .param("incidentType", "Injury")
                .param("severity", "Minor")
                .param("status", "Reported"), employeeToken);
        putOk("/api/incidents/" + incidentId, safetyToken, incidentRequest("Process bay updated"));
        putOk("/api/incidents/" + incidentId + "/assign-investigator", safetyToken,
                body("assignedInvestigatorId", safetyOfficer.getUserId()));

        return incidentId;
    }

    private Long investigationEndpoints(String safetyToken, Long incidentId, User safetyOfficer) throws Exception {
        JsonNode investigation = postCreated("/api/investigations", safetyToken, body(
                "incidentId", incidentId,
                "investigatorId", safetyOfficer.getUserId(),
                "rootCauses", List.of("Guard bypassed"),
                "contributingFactors", List.of("Shift handover gap"),
                "immediateActions", "Area isolated",
                "lessonsLearned", "Verify guards before restart",
                "investigationDate", LocalDate.now().toString()));
        Long investigationId = id(investigation, "investigationId");

        getOk("/api/investigations/" + investigationId, safetyToken);
        ok(get("/api/investigations").param("incidentId", incidentId.toString()), safetyToken);
        putOk("/api/investigations/" + investigationId + "/findings", safetyToken, body(
                "rootCauses", List.of("Guard bypassed"),
                "contributingFactors", List.of("Shift handover gap"),
                "immediateActions", "Area isolated and checked",
                "lessonsLearned", "Verify guards before restart"));
        ok(put("/api/investigations/" + investigationId + "/status")
                .param("status", "Completed")
                .param("correctiveActionsNeeded", "false"), safetyToken);
        ok(put("/api/incidents/" + incidentId + "/status").param("status", "CAPAAssigned"), safetyToken);

        return investigationId;
    }

    private Long[] correctiveActionEndpoints(String safetyToken, Long incidentId, User employee, User verifier)
            throws Exception {
        JsonNode action = postCreated("/api/corrective-actions", safetyToken,
                correctiveActionRequest(incidentId, employee.getUserId(), "Install fixed guard"));
        Long actionId = id(action, "actionId");

        JsonNode batch = postCreated("/api/corrective-actions/batch", safetyToken, body(
                "actions", List.of(correctiveActionRequest(incidentId, employee.getUserId(), "Update handover checklist"))));
        Long batchActionId = id(batch.get(0), "actionId");

        getOk("/api/corrective-actions/" + actionId, safetyToken);
        ok(get("/api/corrective-actions")
                .param("incidentId", incidentId.toString())
                .param("assignedToId", employee.getUserId().toString())
                .param("status", "Open")
                .param("overdue", "false"), safetyToken);
        putOk("/api/corrective-actions/" + actionId, safetyToken,
                correctiveActionRequest(incidentId, employee.getUserId(), "Install locked fixed guard"));
        ok(put("/api/corrective-actions/" + actionId + "/status")
                .param("status", "InProgress")
                .param("verifiedById", verifier.getUserId().toString()), safetyToken);

        return new Long[] { actionId, batchActionId };
    }

    private Long hazardEndpoints(String employeeToken, String safetyToken) throws Exception {
        JsonNode hazard = postCreated("/api/hazards", employeeToken, body(
                "siteId", siteId,
                "location", "Warehouse " + runId,
                "hazardType", "Physical",
                "description", "Loose floor plate",
                "identifiedDate", LocalDate.now().toString()));
        Long hazardId = id(hazard, "hazardId");

        getOk("/api/hazards/" + hazardId, employeeToken);
        ok(get("/api/hazards")
                .param("siteId", siteId.toString())
                .param("hazardType", "Physical")
                .param("status", "Open")
                .param("location", "Warehouse " + runId), employeeToken);
        putOk("/api/hazards/" + hazardId, safetyToken, body(
                "location", "Warehouse " + runId,
                "hazardType", "Physical",
                "description", "Loose floor plate barricaded"));
        ok(put("/api/hazards/" + hazardId + "/status").param("status", "Mitigated"), safetyToken);

        return hazardId;
    }

    private Long riskAssessmentEndpoints(String safetyToken, Long hazardId) throws Exception {
        JsonNode assessment = postCreated("/api/risk-assessments", safetyToken, riskAssessmentRequest(hazardId, 3, 4));
        Long assessmentId = id(assessment, "assessmentId");

        getOk("/api/risk-assessments/" + assessmentId, safetyToken);
        ok(get("/api/risk-assessments")
                .param("hazardId", hazardId.toString())
                .param("minRating", "1")
                .param("maxRating", "25")
                .param("status", "Draft"), safetyToken);
        putOk("/api/risk-assessments/" + assessmentId, safetyToken, riskAssessmentRequest(hazardId, 2, 3));
        ok(put("/api/risk-assessments/" + assessmentId + "/approve"), safetyToken);

        return assessmentId;
    }

    private Long inspectionEndpoints(String safetyToken, User safetyOfficer) throws Exception {
        JsonNode inspection = postCreated("/api/inspections", safetyToken,
                inspectionRequest(safetyOfficer.getUserId(), LocalDate.now().plusDays(5)));
        Long scheduleId = id(inspection, "scheduleId");

        postCreated("/api/inspections/recurring", safetyToken, body(
                "siteId", siteId,
                "inspectionType", "Routine",
                "assignedOfficerId", safetyOfficer.getUserId(),
                "startDate", LocalDate.now().plusDays(6).toString(),
                "intervalDays", 7,
                "occurrences", 1));
        getOk("/api/inspections/" + scheduleId, safetyToken);
        ok(get("/api/inspections")
                .param("siteId", siteId.toString())
                .param("inspectionType", "Routine")
                .param("assignedOfficerId", safetyOfficer.getUserId().toString())
                .param("status", "Scheduled"), safetyToken);
        putOk("/api/inspections/" + scheduleId, safetyToken,
                inspectionRequest(safetyOfficer.getUserId(), LocalDate.now().plusDays(7)));
        ok(put("/api/inspections/" + scheduleId + "/status").param("status", "Completed"), safetyToken);

        return scheduleId;
    }

    private Long[] findingEndpoints(String safetyToken, Long scheduleId, User employee) throws Exception {
        JsonNode finding = postCreated("/api/findings", safetyToken,
                findingRequest(scheduleId, employee.getUserId(), "Damaged guardrail"));
        Long findingId = id(finding, "findingId");

        JsonNode batch = postCreated("/api/findings/batch", safetyToken, body(
                "findings", List.of(findingRequest(scheduleId, employee.getUserId(), "Missing inspection tag"))));
        Long batchFindingId = id(batch.get(0), "findingId");

        getOk("/api/findings/" + findingId, safetyToken);
        ok(get("/api/findings")
                .param("scheduleId", scheduleId.toString())
                .param("findingType", "NonConformance")
                .param("riskLevel", "High")
                .param("status", "Open")
                .param("assignedToId", employee.getUserId().toString()), safetyToken);
        putOk("/api/findings/" + findingId, safetyToken,
                findingRequest(scheduleId, employee.getUserId(), "Damaged guardrail repaired"));
        ok(put("/api/findings/" + findingId + "/status").param("status", "InProgress"), safetyToken);

        return new Long[] { findingId, batchFindingId };
    }

    private PermitFlow permitEndpoints(String ptwToken, String safetyToken, User employee, User safetyOfficer)
            throws Exception {
        LocalDateTime start = LocalDate.now().plusDays(2).atTime(8, 0);
        LocalDateTime end = start.plusHours(4);
        JsonNode permit = postCreated("/api/permits", ptwToken,
                permitRequest(employee.getUserId(), "Pump Room " + runId, start, end));
        Long activePermitId = id(permit, "permitId");

        getOk("/api/permits/" + activePermitId, ptwToken);
        ok(get("/api/permits")
                .param("siteId", siteId.toString())
                .param("permitType", "HotWork")
                .param("status", "Draft")
                .param("workLocation", "Pump Room " + runId)
                .param("issuedToId", employee.getUserId().toString()), ptwToken);
        putOk("/api/permits/" + activePermitId, ptwToken,
                permitRequest(employee.getUserId(), "Pump Room " + runId, start.plusHours(1), end.plusHours(1)));
        ok(put("/api/permits/" + activePermitId + "/submit"), ptwToken);
        putOk("/api/permits/" + activePermitId + "/approve", safetyToken,
                body("approvedById", safetyOfficer.getUserId()));
        ok(put("/api/permits/" + activePermitId + "/activate"), ptwToken);
        ok(put("/api/permits/" + activePermitId + "/status").param("status", "Suspended"), ptwToken);
        ok(put("/api/permits/" + activePermitId + "/status").param("status", "Active"), ptwToken);

        LocalDateTime draftStart = LocalDate.now().plusDays(3).atTime(8, 0);
        JsonNode draftPermit = postCreated("/api/permits", ptwToken,
                permitRequest(employee.getUserId(), "Valve Deck " + runId, draftStart, draftStart.plusHours(2)));
        Long draftPermitId = id(draftPermit, "permitId");

        return new PermitFlow(activePermitId, draftPermitId, end.plusHours(1));
    }

    private void extensionEndpoints(String employeeToken, String ptwToken, String safetyToken, Long permitId,
                                    LocalDateTime currentEnd, User safetyOfficer) throws Exception {
        LocalDateTime firstExtensionEnd = currentEnd.plusHours(2);
        JsonNode extension = postCreated("/api/extensions", employeeToken,
                extensionRequest(permitId, firstExtensionEnd, "Work needs more time"));
        Long extensionId = id(extension, "extensionId");

        getOk("/api/extensions/" + extensionId, employeeToken);
        ok(get("/api/extensions")
                .param("permitId", permitId.toString())
                .param("status", "Requested"), employeeToken);
        putOk("/api/extensions/" + extensionId, ptwToken,
                extensionRequest(permitId, firstExtensionEnd.plusHours(1), "Work needs one more hour"));
        putOk("/api/extensions/" + extensionId + "/approve", safetyToken,
                body("approvedById", safetyOfficer.getUserId()));

        LocalDateTime secondExtensionEnd = firstExtensionEnd.plusHours(4);
        JsonNode rejectExtension = postCreated("/api/extensions", employeeToken,
                extensionRequest(permitId, secondExtensionEnd, "Second shift delay"));
        putOk("/api/extensions/" + id(rejectExtension, "extensionId") + "/reject", safetyToken,
                body("approvedById", safetyOfficer.getUserId()));

        JsonNode deleteExtension = postCreated("/api/extensions", employeeToken,
                extensionRequest(permitId, secondExtensionEnd.plusHours(1), "Cleanup delay"));
        deleteOk("/api/extensions/" + id(deleteExtension, "extensionId"), employeeToken);
    }

    private Long healthRecordEndpoints(String nurseToken, User employee, User nurse) throws Exception {
        JsonNode healthRecord = postCreated("/api/health-records", nurseToken, healthRecordRequest(employee, nurse));
        Long healthRecordId = id(healthRecord, "healthRecordId");

        getOk("/api/health-records/" + healthRecordId, nurseToken);
        ok(get("/api/health-records")
                .param("employeeId", employee.getUserId().toString())
                .param("assessmentType", "Periodic")
                .param("fitnessDecision", "FitForWork")
                .param("status", "Completed")
                .param("conductedById", nurse.getUserId().toString()), nurseToken);
        putOk("/api/health-records/" + healthRecordId, nurseToken, healthRecordRequest(employee, nurse));
        ok(put("/api/health-records/" + healthRecordId + "/status").param("status", "PendingReview"), nurseToken);

        return healthRecordId;
    }

    private Long referralEndpoints(String nurseToken, Long healthRecordId, User employee) throws Exception {
        JsonNode referral = postCreated("/api/referrals", nurseToken, referralRequest(healthRecordId, employee));
        Long referralId = id(referral, "referralId");

        getOk("/api/referrals/" + referralId, nurseToken);
        ok(get("/api/referrals")
                .param("employeeId", employee.getUserId().toString())
                .param("healthRecordId", healthRecordId.toString())
                .param("status", "Referred")
                .param("referredToSpeciality", "Occupational Physician"), nurseToken);
        putOk("/api/referrals/" + referralId, nurseToken, referralRequest(healthRecordId, employee));
        putOk("/api/referrals/" + referralId + "/outcome", nurseToken, body(
                "status", "Attended",
                "outcomeSummary", "Cleared with routine observation"));

        return referralId;
    }

    private Long notificationEndpoints(String adminToken, User employee) throws Exception {
        JsonNode notification = postCreated("/api/notifications", adminToken, body(
                "userId", employee.getUserId(),
                "message", "Smoke test notification",
                "category", "Compliance"));
        Long notificationId = id(notification, "notificationId");

        ok(get("/api/notifications")
                .param("userId", employee.getUserId().toString())
                .param("category", "Compliance")
                .param("status", "Unread"), adminToken);
        getOk("/api/notifications/unread-count?userId=" + employee.getUserId(), adminToken);
        ok(put("/api/notifications/" + notificationId + "/status").param("status", "Read"), adminToken);
        putOk("/api/notifications/bulk-status", adminToken, body(
                "userId", employee.getUserId(),
                "notificationIds", List.of(notificationId),
                "status", "Dismissed"));

        return notificationId;
    }

    private Long analyticsEndpoints(String ehsToken) throws Exception {
        LocalDate from = LocalDate.now().minusDays(7);
        LocalDate to = LocalDate.now();
        JsonNode report = postOk("/api/analytics/reports?scope=Site&siteId=" + siteId
                + "&fromDate=" + from + "&toDate=" + to, ehsToken, null);
        Long reportId = id(report, "reportId");

        getOk("/api/analytics/reports/" + reportId, ehsToken);
        getOk("/api/analytics/reports", ehsToken);
        ok(put("/api/analytics/reports/" + reportId)
                .param("scope", "Site")
                .param("siteId", siteId.toString())
                .param("fromDate", from.toString())
                .param("toDate", to.toString()), ehsToken);
        ok(get("/api/analytics/trend")
                .param("siteId", siteId.toString())
                .param("fromDate", from.toString())
                .param("toDate", to.toString())
                .param("granularity", "daily"), ehsToken);
        ok(get("/api/analytics/reports/" + reportId + "/export/csv"), ehsToken);
        ok(get("/api/analytics/reports/" + reportId + "/export/pdf"), ehsToken);

        return reportId;
    }

    private void auditEndpoints(String complianceToken) throws Exception {
        getOk("/api/audit", complianceToken);
        ok(get("/api/audit/export/csv"), complianceToken);
        ok(get("/api/audit/export/pdf"), complianceToken);
    }

    private Tokens login(User user) throws Exception {
        JsonNode response = postOk("/api/auth/login", null, body(
                "email", user.getEmail(),
                "password", PASSWORD));
        assertTrue(response.hasNonNull("accessToken"));
        assertTrue(response.hasNonNull("refreshToken"));
        return new Tokens(response.get("accessToken").asText(), response.get("refreshToken").asText());
    }

    private TestUsers seedUsers() {
        User admin = seedUser(Role.ADMIN, "admin");
        User ehs = seedUser(Role.EHS_MANAGER, "ehs");
        User compliance = seedUser(Role.COMPLIANCE_OFFICER, "compliance");
        User safety = seedUser(Role.SAFETY_OFFICER, "safety");
        User ptw = seedUser(Role.PTW_COORDINATOR, "ptw");
        User nurse = seedUser(Role.OH_NURSE, "nurse");
        User employee = seedUser(Role.EMPLOYEE, "employee");
        return new TestUsers(admin, ehs, compliance, safety, ptw, nurse, employee);
    }

    private User seedUser(Role role, String label) {
        User user = User.builder()
                .name("Smoke " + label)
                .role(role)
                .email(email(label))
                .phone(phone(label))
                .siteId(siteId)
                .departmentId(departmentId)
                .status(UserStatus.ACTIVE)
                .password(passwordEncoder.encode(PASSWORD))
                .failedLoginAttempts(0)
                .accountLocked(false)
                .build();
        return userRepository.saveAndFlush(user);
    }

    private Map<String, Object> userRequest(String name, String role, String emailPrefix) {
        return body(
                "name", name,
                "role", role,
                "email", email(emailPrefix),
                "phone", phone(emailPrefix),
                "siteId", siteId,
                "departmentId", departmentId,
                "status", "Active",
                "password", PASSWORD);
    }

    private Map<String, Object> incidentRequest(String location) {
        return body(
                "siteId", siteId,
                "incidentDate", LocalDate.now().toString(),
                "incidentType", "Injury",
                "description", "Hand injury during maintenance",
                "location", location,
                "injuredPersonName", "Operator",
                "severity", "Minor");
    }

    private Map<String, Object> correctiveActionRequest(Long incidentId, Long assignedToId, String description) {
        return body(
                "incidentId", incidentId,
                "description", description,
                "assignedToId", assignedToId,
                "dueDate", LocalDate.now().plusDays(10).toString());
    }

    private Map<String, Object> riskAssessmentRequest(Long hazardId, int likelihood, int severity) {
        return body(
                "hazardId", hazardId,
                "taskDescription", "Inspect and repair area",
                "likelihood", likelihood,
                "severity", severity,
                "existingControls", "Barricade in place",
                "additionalControls", "Install permanent plate",
                "residualRisk", "Low after repair",
                "assessmentDate", LocalDate.now().toString());
    }

    private Map<String, Object> inspectionRequest(Long safetyOfficerId, LocalDate plannedDate) {
        return body(
                "siteId", siteId,
                "inspectionType", "Routine",
                "assignedOfficerId", safetyOfficerId,
                "plannedDate", plannedDate.toString());
    }

    private Map<String, Object> findingRequest(Long scheduleId, Long assignedToId, String description) {
        return body(
                "scheduleId", scheduleId,
                "findingType", "NonConformance",
                "description", description,
                "location", "North stair",
                "riskLevel", "High",
                "assignedToId", assignedToId,
                "dueDate", LocalDate.now().plusDays(14).toString());
    }

    private Map<String, Object> permitRequest(Long issuedToId, String location, LocalDateTime start,
                                              LocalDateTime end) {
        return body(
                "permitType", "HotWork",
                "issuedToId", issuedToId,
                "siteId", siteId,
                "workLocation", location,
                "workDescription", "Welding repair",
                "startDateTime", start.toString(),
                "endDateTime", end.toString(),
                "hazardsIdentified", "Hot surfaces and sparks",
                "controlMeasures", "Fire watch and gas testing");
    }

    private Map<String, Object> extensionRequest(Long permitId, LocalDateTime newEndDateTime, String reason) {
        return body(
                "permitId", permitId,
                "newEndDateTime", newEndDateTime.toString(),
                "reason", reason);
    }

    private Map<String, Object> healthRecordRequest(User employee, User nurse) {
        return body(
                "employeeId", employee.getUserId(),
                "assessmentType", "Periodic",
                "assessmentDate", LocalDate.now().toString(),
                "conductedById", nurse.getUserId(),
                "fitnessDecision", "FitForWork",
                "nextAssessmentDate", LocalDate.now().plusMonths(6).toString());
    }

    private Map<String, Object> referralRequest(Long healthRecordId, User employee) {
        return body(
                "healthRecordId", healthRecordId,
                "employeeId", employee.getUserId(),
                "referralReason", "Routine occupational review",
                "referredToSpeciality", "Occupational Physician",
                "referralDate", LocalDate.now().toString());
    }

    private JsonNode postCreated(String path, String token, Object body) throws Exception {
        return json(perform(post(path), token, body, status().isCreated()));
    }

    private JsonNode postOk(String path, String token, Object body) throws Exception {
        return json(perform(post(path), token, body, status().isOk()));
    }

    private JsonNode putOk(String path, String token, Object body) throws Exception {
        return json(perform(put(path), token, body, status().isOk()));
    }

    private JsonNode getOk(String path, String token) throws Exception {
        return json(perform(get(path), token, null, status().isOk()));
    }

    private void deleteOk(String path, String token) throws Exception {
        perform(delete(path), token, null, status().isOk());
    }

    private MvcResult ok(MockHttpServletRequestBuilder request, String token) throws Exception {
        return perform(request, token, null, status().isOk());
    }

    private MvcResult perform(MockHttpServletRequestBuilder request, String token, Object body,
                              ResultMatcher matcher) throws Exception {
        request.accept(MediaType.APPLICATION_JSON);
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        if (body != null) {
            request.contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(body));
        }
        return mockMvc.perform(request)
                .andExpect(matcher)
                .andReturn();
    }

    private JsonNode json(MvcResult result) throws Exception {
        String content = result.getResponse().getContentAsString();
        if (content == null || content.isBlank()) {
            return objectMapper.createObjectNode();
        }
        return objectMapper.readTree(content);
    }

    private Long id(JsonNode node, String fieldName) {
        assertFalse(node == null || node.isMissingNode(), "Response body must be present");
        assertTrue(node.hasNonNull(fieldName), "Response body must contain " + fieldName);
        return node.get(fieldName).asLong();
    }

    private Map<String, Object> body(Object... pairs) {
        Map<String, Object> values = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length; i += 2) {
            values.put((String) pairs[i], pairs[i + 1]);
        }
        return values;
    }

    private String email(String label) {
        return "smoke-" + label + "-" + runId + "@example.com";
    }

    private String phone(String label) {
        String digits = Integer.toString(Math.abs(label.hashCode()));
        return "900" + digits.substring(0, Math.min(7, digits.length()));
    }

    private record Tokens(String accessToken, String refreshToken) {
    }

    private record TestUsers(User admin, User ehs, User compliance, User safety, User ptw, User nurse, User employee) {
    }

    private record PermitFlow(Long activePermitId, Long draftPermitId, LocalDateTime currentEndDateTime) {
    }
}
