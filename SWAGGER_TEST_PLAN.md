# SafetyDesk Swagger Copy-Paste Test Plan

This is the correct Swagger test flow for stories 9-24.

Important: database IDs are generated when you create records. Everywhere you see a value like `SAFETY_ID`, replace it with the numeric `userId` returned by Swagger. Do not put quotes around numeric IDs.

All other values are fixed copy-paste values.

## 1. Start App And Open Swagger

Run:

```powershell
.\mvnw.cmd spring-boot:run
```

Open:

```text
http://localhost:9090/swagger-ui.html
```

If needed:

```text
http://localhost:9090/swagger-ui/index.html
```

## 2. Login Admin First

Endpoint:

```text
POST /api/auth/login
```

Body:

```json
{
  "email": "admin@safetydesk.com",
  "password": "Admin@12345"
}
```

Expected:

```text
200 OK
```

Copy `accessToken`. Click Swagger `Authorize` and paste the token.

Use this token name in the plan:

```text
adminToken
```

## 3. Create All Required Users

Authorize Swagger with `adminToken`.

Endpoint for every user:

```text
POST /api/users
```

Expected for each:

```text
201 Created
```

Save the returned `userId` values:

```text
EHS_ID
COMPLIANCE_ID
SAFETY_ID
PTW_ID
NURSE_ID
EMPLOYEE_ID
TEMP_USER_ID
```

### Create EHS Manager

```json
{
  "name": "Swagger EHS",
  "role": "EHSManager",
  "email": "ehs@safetydesk.test",
  "phone": "9000000002",
  "siteId": 1001,
  "departmentId": 10,
  "status": "Active",
  "password": "Password123!"
}
```

### Create Compliance Officer

```json
{
  "name": "Swagger Compliance",
  "role": "ComplianceOfficer",
  "email": "compliance@safetydesk.test",
  "phone": "9000000003",
  "siteId": 1001,
  "departmentId": 10,
  "status": "Active",
  "password": "Password123!"
}
```

### Create Safety Officer

```json
{
  "name": "Swagger Safety",
  "role": "SafetyOfficer",
  "email": "safety@safetydesk.test",
  "phone": "9000000004",
  "siteId": 1001,
  "departmentId": 10,
  "status": "Active",
  "password": "Password123!"
}
```

### Create PTW Coordinator

```json
{
  "name": "Swagger PTW",
  "role": "PTWCoordinator",
  "email": "ptw@safetydesk.test",
  "phone": "9000000005",
  "siteId": 1001,
  "departmentId": 10,
  "status": "Active",
  "password": "Password123!"
}
```

### Create OH Nurse

```json
{
  "name": "Swagger Nurse",
  "role": "OHNurse",
  "email": "nurse@safetydesk.test",
  "phone": "9000000006",
  "siteId": 1001,
  "departmentId": 10,
  "status": "Active",
  "password": "Password123!"
}
```

### Create Employee

```json
{
  "name": "Swagger Employee",
  "role": "Employee",
  "email": "employee@safetydesk.test",
  "phone": "9000000007",
  "siteId": 1001,
  "departmentId": 10,
  "status": "Active",
  "password": "Password123!"
}
```

### Create Temp User

```json
{
  "name": "Swagger Temp",
  "role": "Employee",
  "email": "temp@safetydesk.test",
  "phone": "9000000008",
  "siteId": 1001,
  "departmentId": 10,
  "status": "Active",
  "password": "Password123!"
}
```

## 4. Login Each Role And Save Tokens

Use:

```text
POST /api/auth/login
```

### EHS Login

```json
{
  "email": "ehs@safetydesk.test",
  "password": "Password123!"
}
```

Save:

```text
ehsToken
```

### Compliance Login

```json
{
  "email": "compliance@safetydesk.test",
  "password": "Password123!"
}
```

Save:

```text
complianceToken
```

### Safety Login

```json
{
  "email": "safety@safetydesk.test",
  "password": "Password123!"
}
```

Save:

```text
safetyToken
```

### PTW Login

```json
{
  "email": "ptw@safetydesk.test",
  "password": "Password123!"
}
```

Save:

```text
ptwToken
```

### OH Nurse Login

```json
{
  "email": "nurse@safetydesk.test",
  "password": "Password123!"
}
```

Save:

```text
nurseToken
```

### Employee Login

```json
{
  "email": "employee@safetydesk.test",
  "password": "Password123!"
}
```

Save:

```text
employeeToken
```

## 5. Access Matrix

Use this to know which user should be authorized in Swagger.

```text
Auth login/refresh:
No token needed.

Users:
Create/update/delete = Admin or EHS Manager.
Read users = any logged-in user.

Audit:
Admin, EHS Manager, Compliance Officer only.

Incidents:
Create/read = any logged-in user.
Update/assign/status/delete = Safety Officer or EHS Manager.

Investigations:
Read = any logged-in user.
Create/update/delete = assigned investigator, Safety Officer, EHS Manager, or Admin.

Corrective Actions:
Read = any logged-in user.
Create/update/status/delete = Safety Officer or EHS Manager.

Hazards:
Read = any logged-in user.
Create/update = Employee, Safety Officer, or EHS Manager.
Status/delete = Safety Officer or EHS Manager.

Risk Assessments:
Read = any logged-in user.
Create/update/approve/delete = Safety Officer or EHS Manager.

Inspections:
Read = any logged-in user.
Create/update/status/delete = Safety Officer or EHS Manager.

Findings:
Read = any logged-in user.
Create/update/status/delete = Safety Officer or EHS Manager.

Permits:
Read = any logged-in user.
Create/update/submit/approve/activate/status/delete = PTW Coordinator, Safety Officer, or EHS Manager.

Permit Extensions:
Read = any logged-in user.
Request = permit issued-to Employee or PTW Coordinator.
Update/approve/reject = PTW Coordinator or Safety Officer.
Delete = requester, PTW Coordinator, Safety Officer, or Admin.

Health Records:
Create/update/status/delete = OH Nurse or EHS Manager.
Read = OH Nurse, EHS Manager, or the employee for their own record.

Referrals:
Create/update/outcome/delete = OH Nurse or EHS Manager.
Read = OH Nurse, EHS Manager, or the employee for their own referral.

Notifications:
Any logged-in user can access notification endpoints in the current project.

Analytics:
Admin, EHS Manager, Compliance Officer only.
```

Answer to your question: other users cannot use restricted write/update/delete endpoints unless their role is allowed above. Some read endpoints are intentionally available to any logged-in user. Health and referral reads are restricted to OH Nurse, EHS Manager, or the employee themselves.

## 6. User Endpoint Tests

### 6.1 Authorize As Admin

Authorize Swagger with:

```text
adminToken
```

### 6.2 Get All Users

```text
GET /api/users
```

Expected:

```text
200 OK
```

### 6.3 Get Temp User

```text
GET /api/users/{TEMP_USER_ID}
```

Expected:

```text
200 OK
```

### 6.4 Update Temp User

```text
PUT /api/users/{TEMP_USER_ID}
```

Body:

```json
{
  "name": "Swagger Temp Updated",
  "role": "Employee",
  "email": "temp.updated@safetydesk.test",
  "phone": "9000000099",
  "siteId": 1001,
  "departmentId": 10,
  "status": "Active"
}
```

Expected:

```text
200 OK
```

## 7. Incident Flow

### 7.1 Authorize As Employee

Authorize Swagger with:

```text
employeeToken
```

### 7.2 Create Incident

```text
POST /api/incidents
```

Body:

```json
{
  "siteId": 1001,
  "incidentDate": "2026-06-20",
  "incidentType": "Injury",
  "description": "Hand injury during maintenance",
  "location": "Process Bay",
  "injuredPersonName": "Operator",
  "severity": "Minor"
}
```

Expected:

```text
201 Created
```

Save:

```text
INCIDENT_ID
```

### 7.3 Get Incident As Employee

```text
GET /api/incidents/{INCIDENT_ID}
```

Expected:

```text
200 OK
```

### 7.4 Authorize As Safety Officer

Authorize Swagger with:

```text
safetyToken
```

### 7.5 Search Incidents

```text
GET /api/incidents?siteId=1001&incidentType=Injury&severity=Minor&status=Reported
```

Expected:

```text
200 OK
```

### 7.6 Update Incident

```text
PUT /api/incidents/{INCIDENT_ID}
```

Body:

```json
{
  "siteId": 1001,
  "incidentDate": "2026-06-20",
  "incidentType": "Injury",
  "description": "Hand injury during maintenance updated",
  "location": "Process Bay Updated",
  "injuredPersonName": "Operator",
  "severity": "Minor"
}
```

Expected:

```text
200 OK
```

### 7.7 Assign Investigator

```text
PUT /api/incidents/{INCIDENT_ID}/assign-investigator
```

Body:

```json
{
  "assignedInvestigatorId": SAFETY_ID
}
```

Expected:

```text
200 OK
status = UnderInvestigation
```

## 8. Investigation Flow

Keep Swagger authorized with:

```text
safetyToken
```

### 8.1 Create Investigation

```text
POST /api/investigations
```

Body:

```json
{
  "incidentId": INCIDENT_ID,
  "investigatorId": SAFETY_ID,
  "rootCauses": [
    "Guard bypassed"
  ],
  "contributingFactors": [
    "Shift handover gap"
  ],
  "immediateActions": "Area isolated",
  "lessonsLearned": "Verify guards before restart",
  "investigationDate": "2026-06-20"
}
```

Expected:

```text
201 Created
status = InProgress
```

Save:

```text
INVESTIGATION_ID
```

### 8.2 Get Investigation

```text
GET /api/investigations/{INVESTIGATION_ID}
```

Expected:

```text
200 OK
```

### 8.3 Search Investigation

```text
GET /api/investigations?incidentId={INCIDENT_ID}
```

Expected:

```text
200 OK
```

### 8.4 Update Investigation Findings

```text
PUT /api/investigations/{INVESTIGATION_ID}/findings
```

Body:

```json
{
  "rootCauses": [
    "Guard bypassed"
  ],
  "contributingFactors": [
    "Shift handover gap"
  ],
  "immediateActions": "Area isolated and checked",
  "lessonsLearned": "Verify guards before restart"
}
```

Expected:

```text
200 OK
```

### 8.5 Complete Investigation

```text
PUT /api/investigations/{INVESTIGATION_ID}/status?status=Completed&correctiveActionsNeeded=false
```

Expected:

```text
200 OK
status = Completed
```

### 8.6 Move Incident To CAPA Assigned

```text
PUT /api/incidents/{INCIDENT_ID}/status?status=CAPAAssigned
```

Expected:

```text
200 OK
status = CAPAAssigned
```

## 9. Corrective Action Flow

Keep Swagger authorized with:

```text
safetyToken
```

### 9.1 Create Corrective Action

```text
POST /api/corrective-actions
```

Body:

```json
{
  "incidentId": INCIDENT_ID,
  "description": "Install fixed guard",
  "assignedToId": EMPLOYEE_ID,
  "dueDate": "2026-06-30"
}
```

Expected:

```text
201 Created
status = Open
```

Save:

```text
ACTION_ID
```

### 9.2 Create Corrective Actions Batch

```text
POST /api/corrective-actions/batch
```

Body:

```json
{
  "actions": [
    {
      "incidentId": INCIDENT_ID,
      "description": "Update handover checklist",
      "assignedToId": EMPLOYEE_ID,
      "dueDate": "2026-06-30"
    }
  ]
}
```

Expected:

```text
201 Created
```

### 9.3 Get Corrective Action

```text
GET /api/corrective-actions/{ACTION_ID}
```

Expected:

```text
200 OK
```

### 9.4 Search Corrective Actions

```text
GET /api/corrective-actions?incidentId={INCIDENT_ID}&assignedToId={EMPLOYEE_ID}&status=Open&overdue=false
```

Expected:

```text
200 OK
```

### 9.5 Update Corrective Action

```text
PUT /api/corrective-actions/{ACTION_ID}
```

Body:

```json
{
  "incidentId": INCIDENT_ID,
  "description": "Install locked fixed guard",
  "assignedToId": EMPLOYEE_ID,
  "dueDate": "2026-06-30"
}
```

Expected:

```text
200 OK
```

### 9.6 Move Corrective Action To In Progress

```text
PUT /api/corrective-actions/{ACTION_ID}/status?status=InProgress&verifiedById={EHS_ID}
```

Expected:

```text
200 OK
status = InProgress
```

## 10. Hazard Flow

### 10.1 Authorize As Employee

Authorize Swagger with:

```text
employeeToken
```

### 10.2 Create Hazard

```text
POST /api/hazards
```

Body:

```json
{
  "siteId": 1001,
  "location": "Warehouse",
  "hazardType": "Physical",
  "description": "Loose floor plate",
  "identifiedDate": "2026-06-20"
}
```

Expected:

```text
201 Created
status = Open
```

Save:

```text
HAZARD_ID
```

### 10.3 Get Hazard

```text
GET /api/hazards/{HAZARD_ID}
```

Expected:

```text
200 OK
```

### 10.4 Authorize As Safety Officer

Authorize Swagger with:

```text
safetyToken
```

### 10.5 Search Hazards

```text
GET /api/hazards?siteId=1001&hazardType=Physical&status=Open&location=Warehouse
```

Expected:

```text
200 OK
```

### 10.6 Update Hazard

```text
PUT /api/hazards/{HAZARD_ID}
```

Body:

```json
{
  "location": "Warehouse",
  "hazardType": "Physical",
  "description": "Loose floor plate barricaded"
}
```

Expected:

```text
200 OK
```

### 10.7 Mitigate Hazard

```text
PUT /api/hazards/{HAZARD_ID}/status?status=Mitigated
```

Expected:

```text
200 OK
status = Mitigated
```

## 11. Risk Assessment Flow

Keep Swagger authorized with:

```text
safetyToken
```

### 11.1 Create Risk Assessment

```text
POST /api/risk-assessments
```

Body:

```json
{
  "hazardId": HAZARD_ID,
  "taskDescription": "Inspect and repair area",
  "likelihood": 3,
  "severity": 4,
  "existingControls": "Barricade in place",
  "additionalControls": "Install permanent plate",
  "residualRisk": "Low after repair",
  "assessmentDate": "2026-06-20"
}
```

Expected:

```text
201 Created
riskRating = 12
status = Draft
```

Save:

```text
ASSESSMENT_ID
```

### 11.2 Get Risk Assessment

```text
GET /api/risk-assessments/{ASSESSMENT_ID}
```

Expected:

```text
200 OK
```

### 11.3 Search Risk Assessments

```text
GET /api/risk-assessments?hazardId={HAZARD_ID}&minRating=1&maxRating=25&status=Draft
```

Expected:

```text
200 OK
```

### 11.4 Update Risk Assessment

```text
PUT /api/risk-assessments/{ASSESSMENT_ID}
```

Body:

```json
{
  "hazardId": HAZARD_ID,
  "taskDescription": "Inspect and repair area updated",
  "likelihood": 2,
  "severity": 3,
  "existingControls": "Barricade in place",
  "additionalControls": "Install permanent plate",
  "residualRisk": "Low after repair",
  "assessmentDate": "2026-06-20"
}
```

Expected:

```text
200 OK
riskRating = 6
```

### 11.5 Approve Risk Assessment

```text
PUT /api/risk-assessments/{ASSESSMENT_ID}/approve
```

Expected:

```text
200 OK
status = Approved
```

## 12. Inspection Flow

Keep Swagger authorized with:

```text
safetyToken
```

### 12.1 Create Inspection

```text
POST /api/inspections
```

Body:

```json
{
  "siteId": 1001,
  "inspectionType": "Routine",
  "assignedOfficerId": SAFETY_ID,
  "plannedDate": "2026-06-25"
}
```

Expected:

```text
201 Created
status = Scheduled
```

Save:

```text
SCHEDULE_ID
```

### 12.2 Create Recurring Inspections

```text
POST /api/inspections/recurring
```

Body:

```json
{
  "siteId": 1001,
  "inspectionType": "Routine",
  "assignedOfficerId": SAFETY_ID,
  "startDate": "2026-06-26",
  "intervalDays": 7,
  "occurrences": 2
}
```

Expected:

```text
201 Created
```

### 12.3 Get Inspection

```text
GET /api/inspections/{SCHEDULE_ID}
```

Expected:

```text
200 OK
```

### 12.4 Search Inspections

```text
GET /api/inspections?siteId=1001&inspectionType=Routine&assignedOfficerId={SAFETY_ID}&status=Scheduled
```

Expected:

```text
200 OK
```

### 12.5 Update Inspection

```text
PUT /api/inspections/{SCHEDULE_ID}
```

Body:

```json
{
  "siteId": 1001,
  "inspectionType": "Routine",
  "assignedOfficerId": SAFETY_ID,
  "plannedDate": "2026-06-27"
}
```

Expected:

```text
200 OK
```

### 12.6 Complete Inspection

```text
PUT /api/inspections/{SCHEDULE_ID}/status?status=Completed
```

Expected:

```text
200 OK
status = Completed
```

## 13. Finding Flow

Keep Swagger authorized with:

```text
safetyToken
```

### 13.1 Create Finding

```text
POST /api/findings
```

Body:

```json
{
  "scheduleId": SCHEDULE_ID,
  "findingType": "NonConformance",
  "description": "Damaged guardrail",
  "location": "North stair",
  "riskLevel": "High",
  "assignedToId": EMPLOYEE_ID,
  "dueDate": "2026-07-04"
}
```

Expected:

```text
201 Created
status = Open
```

Save:

```text
FINDING_ID
```

### 13.2 Create Findings Batch

```text
POST /api/findings/batch
```

Body:

```json
{
  "findings": [
    {
      "scheduleId": SCHEDULE_ID,
      "findingType": "NonConformance",
      "description": "Missing inspection tag",
      "location": "North stair",
      "riskLevel": "High",
      "assignedToId": EMPLOYEE_ID,
      "dueDate": "2026-07-04"
    }
  ]
}
```

Expected:

```text
201 Created
```

### 13.3 Get Finding

```text
GET /api/findings/{FINDING_ID}
```

Expected:

```text
200 OK
```

### 13.4 Search Findings

```text
GET /api/findings?scheduleId={SCHEDULE_ID}&findingType=NonConformance&riskLevel=High&status=Open&assignedToId={EMPLOYEE_ID}
```

Expected:

```text
200 OK
```

### 13.5 Update Finding

```text
PUT /api/findings/{FINDING_ID}
```

Body:

```json
{
  "scheduleId": SCHEDULE_ID,
  "findingType": "NonConformance",
  "description": "Damaged guardrail repaired",
  "location": "North stair",
  "riskLevel": "High",
  "assignedToId": EMPLOYEE_ID,
  "dueDate": "2026-07-04"
}
```

Expected:

```text
200 OK
```

### 13.6 Move Finding To In Progress

```text
PUT /api/findings/{FINDING_ID}/status?status=InProgress
```

Expected:

```text
200 OK
status = InProgress
```

## 14. Permit Flow

### 14.1 Authorize As PTW Coordinator

Authorize Swagger with:

```text
ptwToken
```

### 14.2 Create Permit

```text
POST /api/permits
```

Body:

```json
{
  "permitType": "HotWork",
  "issuedToId": EMPLOYEE_ID,
  "siteId": 1001,
  "workLocation": "Pump Room Swagger",
  "workDescription": "Welding repair",
  "startDateTime": "2026-06-22T08:00:00",
  "endDateTime": "2026-06-22T12:00:00",
  "hazardsIdentified": "Hot surfaces and sparks",
  "controlMeasures": "Fire watch and gas testing"
}
```

Expected:

```text
201 Created
status = Draft
```

Save:

```text
PERMIT_ID
```

### 14.3 Get Permit

```text
GET /api/permits/{PERMIT_ID}
```

Expected:

```text
200 OK
```

### 14.4 Search Permits

```text
GET /api/permits?siteId=1001&permitType=HotWork&status=Draft&workLocation=Pump%20Room%20Swagger&issuedToId={EMPLOYEE_ID}
```

Expected:

```text
200 OK
```

### 14.5 Update Permit

```text
PUT /api/permits/{PERMIT_ID}
```

Body:

```json
{
  "permitType": "HotWork",
  "issuedToId": EMPLOYEE_ID,
  "siteId": 1001,
  "workLocation": "Pump Room Swagger",
  "workDescription": "Welding repair updated",
  "startDateTime": "2026-06-22T09:00:00",
  "endDateTime": "2026-06-22T13:00:00",
  "hazardsIdentified": "Hot surfaces and sparks",
  "controlMeasures": "Fire watch and gas testing"
}
```

Expected:

```text
200 OK
```

### 14.6 Submit Permit

```text
PUT /api/permits/{PERMIT_ID}/submit
```

Expected:

```text
200 OK
status = PendingApproval
```

### 14.7 Authorize As Safety Officer

Authorize Swagger with:

```text
safetyToken
```

### 14.8 Approve Permit

```text
PUT /api/permits/{PERMIT_ID}/approve
```

Body:

```json
{
  "approvedById": SAFETY_ID
}
```

Expected:

```text
200 OK
approvedById = SAFETY_ID
```

### 14.9 Authorize As PTW Coordinator

Authorize Swagger with:

```text
ptwToken
```

### 14.10 Activate Permit

```text
PUT /api/permits/{PERMIT_ID}/activate
```

Expected:

```text
200 OK
status = Active
```

### 14.11 Suspend Permit

```text
PUT /api/permits/{PERMIT_ID}/status?status=Suspended
```

Expected:

```text
200 OK
status = Suspended
```

### 14.12 Reactivate Permit

```text
PUT /api/permits/{PERMIT_ID}/status?status=Active
```

Expected:

```text
200 OK
status = Active
```

### 14.13 Create Draft Permit For Delete Test

```text
POST /api/permits
```

Body:

```json
{
  "permitType": "HotWork",
  "issuedToId": EMPLOYEE_ID,
  "siteId": 1001,
  "workLocation": "Valve Deck Swagger",
  "workDescription": "Welding repair",
  "startDateTime": "2026-06-23T08:00:00",
  "endDateTime": "2026-06-23T10:00:00",
  "hazardsIdentified": "Hot surfaces and sparks",
  "controlMeasures": "Fire watch and gas testing"
}
```

Expected:

```text
201 Created
status = Draft
```

Save:

```text
DRAFT_PERMIT_ID
```

### 14.14 Delete Draft Permit

```text
DELETE /api/permits/{DRAFT_PERMIT_ID}
```

Expected:

```text
200 OK
```

## 15. Permit Extension Flow

### 15.1 Authorize As Employee

Authorize Swagger with:

```text
employeeToken
```

### 15.2 Request Extension

```text
POST /api/extensions
```

Body:

```json
{
  "permitId": PERMIT_ID,
  "newEndDateTime": "2026-06-22T14:00:00",
  "reason": "Work needs more time"
}
```

Expected:

```text
201 Created
status = Requested
```

Save:

```text
EXTENSION_ID
```

### 15.3 Get Extension

```text
GET /api/extensions/{EXTENSION_ID}
```

Expected:

```text
200 OK
```

### 15.4 Search Extensions

```text
GET /api/extensions?permitId={PERMIT_ID}&status=Requested
```

Expected:

```text
200 OK
```

### 15.5 Authorize As PTW Coordinator

Authorize Swagger with:

```text
ptwToken
```

### 15.6 Update Extension

```text
PUT /api/extensions/{EXTENSION_ID}
```

Body:

```json
{
  "permitId": PERMIT_ID,
  "newEndDateTime": "2026-06-22T15:00:00",
  "reason": "Work needs one more hour"
}
```

Expected:

```text
200 OK
```

### 15.7 Authorize As Safety Officer

Authorize Swagger with:

```text
safetyToken
```

### 15.8 Approve Extension

```text
PUT /api/extensions/{EXTENSION_ID}/approve
```

Body:

```json
{
  "approvedById": SAFETY_ID
}
```

Expected:

```text
200 OK
status = Approved
```

### 15.9 Authorize As Employee And Create Reject Extension

Authorize Swagger with:

```text
employeeToken
```

```text
POST /api/extensions
```

Body:

```json
{
  "permitId": PERMIT_ID,
  "newEndDateTime": "2026-06-22T16:00:00",
  "reason": "Second shift delay"
}
```

Save:

```text
REJECT_EXTENSION_ID
```

### 15.10 Authorize As Safety And Reject Extension

Authorize Swagger with:

```text
safetyToken
```

```text
PUT /api/extensions/{REJECT_EXTENSION_ID}/reject
```

Body:

```json
{
  "approvedById": SAFETY_ID
}
```

Expected:

```text
200 OK
status = Rejected
```

### 15.11 Authorize As Employee And Create Delete Extension

Authorize Swagger with:

```text
employeeToken
```

```text
POST /api/extensions
```

Body:

```json
{
  "permitId": PERMIT_ID,
  "newEndDateTime": "2026-06-22T17:00:00",
  "reason": "Cleanup delay"
}
```

Save:

```text
DELETE_EXTENSION_ID
```

### 15.12 Delete Requested Extension As Employee

```text
DELETE /api/extensions/{DELETE_EXTENSION_ID}
```

Expected:

```text
200 OK
```

## 16. Health Record Flow

### 16.1 Authorize As OH Nurse

Authorize Swagger with:

```text
nurseToken
```

### 16.2 Create Health Record

```text
POST /api/health-records
```

Body:

```json
{
  "employeeId": EMPLOYEE_ID,
  "assessmentType": "Periodic",
  "assessmentDate": "2026-06-20",
  "conductedById": NURSE_ID,
  "fitnessDecision": "FitForWork",
  "nextAssessmentDate": "2026-12-20"
}
```

Expected:

```text
201 Created
status = Completed
```

Save:

```text
HEALTH_RECORD_ID
```

### 16.3 Get Health Record As Nurse

```text
GET /api/health-records/{HEALTH_RECORD_ID}
```

Expected:

```text
200 OK
```

### 16.4 Search Health Records As Nurse

```text
GET /api/health-records?employeeId={EMPLOYEE_ID}&assessmentType=Periodic&fitnessDecision=FitForWork&status=Completed&conductedById={NURSE_ID}
```

Expected:

```text
200 OK
```

### 16.5 Update Health Record

```text
PUT /api/health-records/{HEALTH_RECORD_ID}
```

Body:

```json
{
  "employeeId": EMPLOYEE_ID,
  "assessmentType": "Periodic",
  "assessmentDate": "2026-06-20",
  "conductedById": NURSE_ID,
  "fitnessDecision": "FitForWork",
  "nextAssessmentDate": "2026-12-20"
}
```

Expected:

```text
200 OK
```

### 16.6 Update Health Record Status

```text
PUT /api/health-records/{HEALTH_RECORD_ID}/status?status=PendingReview
```

Expected:

```text
200 OK
status = PendingReview
```

### 16.7 Verify Own Employee Can Read Own Health Record

Authorize Swagger with:

```text
employeeToken
```

```text
GET /api/health-records/{HEALTH_RECORD_ID}
```

Expected:

```text
200 OK
```

## 17. Referral Flow

### 17.1 Authorize As OH Nurse

Authorize Swagger with:

```text
nurseToken
```

### 17.2 Create Referral

```text
POST /api/referrals
```

Body:

```json
{
  "healthRecordId": HEALTH_RECORD_ID,
  "employeeId": EMPLOYEE_ID,
  "referralReason": "Routine occupational review",
  "referredToSpeciality": "Occupational Physician",
  "referralDate": "2026-06-20"
}
```

Expected:

```text
201 Created
status = Referred
```

Save:

```text
REFERRAL_ID
```

### 17.3 Get Referral As Nurse

```text
GET /api/referrals/{REFERRAL_ID}
```

Expected:

```text
200 OK
```

### 17.4 Search Referrals As Nurse

```text
GET /api/referrals?employeeId={EMPLOYEE_ID}&healthRecordId={HEALTH_RECORD_ID}&status=Referred&referredToSpeciality=Occupational%20Physician
```

Expected:

```text
200 OK
```

### 17.5 Update Referral

```text
PUT /api/referrals/{REFERRAL_ID}
```

Body:

```json
{
  "healthRecordId": HEALTH_RECORD_ID,
  "employeeId": EMPLOYEE_ID,
  "referralReason": "Routine occupational review updated",
  "referredToSpeciality": "Occupational Physician",
  "referralDate": "2026-06-20"
}
```

Expected:

```text
200 OK
```

### 17.6 Update Referral Outcome

```text
PUT /api/referrals/{REFERRAL_ID}/outcome
```

Body:

```json
{
  "status": "Attended",
  "outcomeSummary": "Cleared with routine observation"
}
```

Expected:

```text
200 OK
status = Attended
```

### 17.7 Verify Own Employee Can Read Own Referral

Authorize Swagger with:

```text
employeeToken
```

```text
GET /api/referrals/{REFERRAL_ID}
```

Expected:

```text
200 OK
```

## 18. Notification Flow

### 18.1 Authorize As Admin

Authorize Swagger with:

```text
adminToken
```

### 18.2 Create Notification

```text
POST /api/notifications
```

Body:

```json
{
  "userId": EMPLOYEE_ID,
  "message": "Swagger test notification",
  "category": "Compliance"
}
```

Expected:

```text
201 Created
status = Unread
```

Save:

```text
NOTIFICATION_ID
```

### 18.3 Search Notifications

```text
GET /api/notifications?userId={EMPLOYEE_ID}&category=Compliance&status=Unread
```

Expected:

```text
200 OK
```

### 18.4 Get Unread Count

```text
GET /api/notifications/unread-count?userId={EMPLOYEE_ID}
```

Expected:

```text
200 OK
```

### 18.5 Mark Notification Read

```text
PUT /api/notifications/{NOTIFICATION_ID}/status?status=Read
```

Expected:

```text
200 OK
status = Read
```

### 18.6 Bulk Dismiss Notification

```text
PUT /api/notifications/bulk-status
```

Body:

```json
{
  "userId": EMPLOYEE_ID,
  "notificationIds": [
    NOTIFICATION_ID
  ],
  "status": "Dismissed"
}
```

Expected:

```text
200 OK
```

## 19. Analytics Flow

### 19.1 Authorize As EHS Manager

Authorize Swagger with:

```text
ehsToken
```

### 19.2 Generate Report

```text
POST /api/analytics/reports?scope=Site&siteId=1001&fromDate=2026-06-01&toDate=2026-06-20
```

Expected:

```text
200 OK
```

Save:

```text
REPORT_ID
```

### 19.3 Get Report

```text
GET /api/analytics/reports/{REPORT_ID}
```

Expected:

```text
200 OK
```

### 19.4 Get All Reports

```text
GET /api/analytics/reports
```

Expected:

```text
200 OK
```

### 19.5 Update Report

```text
PUT /api/analytics/reports/{REPORT_ID}?scope=Site&siteId=1001&fromDate=2026-06-01&toDate=2026-06-20
```

Expected:

```text
200 OK
```

### 19.6 Trend

```text
GET /api/analytics/trend?siteId=1001&fromDate=2026-06-01&toDate=2026-06-20&granularity=daily
```

Expected:

```text
200 OK
```

### 19.7 Export CSV

```text
GET /api/analytics/reports/{REPORT_ID}/export/csv
```

Expected:

```text
200 OK
text/csv
```

### 19.8 Export PDF

```text
GET /api/analytics/reports/{REPORT_ID}/export/pdf
```

Expected:

```text
200 OK
application/pdf
```

## 20. Audit Flow

### 20.1 Authorize As Compliance Officer

Authorize Swagger with:

```text
complianceToken
```

### 20.2 Search Audit Logs

```text
GET /api/audit
```

Expected:

```text
200 OK
```

### 20.3 Export Audit CSV

```text
GET /api/audit/export/csv
```

Expected:

```text
200 OK
text/csv
```

### 20.4 Export Audit PDF

```text
GET /api/audit/export/pdf
```

Expected:

```text
200 OK
application/pdf
```

## 21. Access Denied Checks

These are optional but useful to prove other users do not get restricted access.

### 21.1 Employee Cannot Delete User

Authorize Swagger with:

```text
employeeToken
```

Call:

```text
DELETE /api/users/{TEMP_USER_ID}
```

Expected:

```text
403 Forbidden
```

### 21.2 Employee Cannot Approve Risk Assessment

Authorize Swagger with:

```text
employeeToken
```

Call:

```text
PUT /api/risk-assessments/{ASSESSMENT_ID}/approve
```

Expected:

```text
403 Forbidden
```

### 21.3 Safety Officer Cannot Read Another Employee Health Record

Authorize Swagger with:

```text
safetyToken
```

Call:

```text
GET /api/health-records/{HEALTH_RECORD_ID}
```

Expected:

```text
403 Forbidden
```

### 21.4 PTW Coordinator Cannot Access Analytics

Authorize Swagger with:

```text
ptwToken
```

Call:

```text
GET /api/analytics/reports
```

Expected:

```text
403 Forbidden
```

## 22. Cleanup Flow

Use the roles shown below.

### 22.1 Authorize As Admin

```text
DELETE /api/notifications/{NOTIFICATION_ID}
```

Expected:

```text
200 OK
```

### 22.2 Authorize As OH Nurse

```text
DELETE /api/referrals/{REFERRAL_ID}
```

```text
DELETE /api/health-records/{HEALTH_RECORD_ID}
```

Expected:

```text
200 OK
```

### 22.3 Authorize As Safety Officer

```text
DELETE /api/findings/{FINDING_ID}
```

```text
DELETE /api/inspections/{SCHEDULE_ID}
```

```text
DELETE /api/risk-assessments/{ASSESSMENT_ID}
```

```text
DELETE /api/hazards/{HAZARD_ID}
```

```text
DELETE /api/corrective-actions/{ACTION_ID}
```

```text
DELETE /api/investigations/{INVESTIGATION_ID}
```

```text
DELETE /api/incidents/{INCIDENT_ID}
```

Expected:

```text
200 OK
```

### 22.4 Authorize As EHS Manager

```text
DELETE /api/analytics/reports/{REPORT_ID}
```

Expected:

```text
200 OK
```

### 22.5 Authorize As Admin

```text
DELETE /api/users/{TEMP_USER_ID}
```

Expected:

```text
200 OK
```

## 23. Common Expected Errors

No token or expired token:

```text
401 Unauthorized
```

Wrong role:

```json
{
  "message": "Access denied"
}
```

Validation error:

```json
{
  "message": "Validation failed",
  "errors": {
    "fieldName": "reason"
  }
}
```

Duplicate email:

```json
{
  "message": "A user with email '...' already exists"
}
```

Not found:

```json
{
  "message": "Resource not found message"
}
```

## 24. Swagger Docs Check

No token needed.

```text
GET /v3/api-docs
```

Expected:

```text
200 OK
```

