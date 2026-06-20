package com.cts.safetydesk.mapper;

import org.springframework.stereotype.Component;

import com.cts.safetydesk.dto.request.InspectionRequest;
import com.cts.safetydesk.dto.response.InspectionResponse;
import com.cts.safetydesk.entity.InspectionSchedule;
import com.cts.safetydesk.entity.User;
import com.cts.safetydesk.exception.ResourceNotFoundException;
import com.cts.safetydesk.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class InspectionMapper {

    private final UserRepository userRepository;

    public InspectionSchedule toEntity(InspectionRequest request) {
        User assignedOfficer = userRepository.findById(request.getAssignedOfficerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Assigned officer (User) not found with id: " + request.getAssignedOfficerId()));

        return InspectionSchedule.builder()
                .siteId(request.getSiteId())
                .inspectionType(request.getInspectionType())
                .assignedOfficer(assignedOfficer)
                .plannedDate(request.getPlannedDate())
                // status set by the service
                .build();
    }

    public InspectionResponse toResponse(InspectionSchedule schedule) {
        return InspectionResponse.builder()
                .scheduleId(schedule.getScheduleId())
                .siteId(schedule.getSiteId())
                .inspectionType(schedule.getInspectionType())
                .assignedOfficerId(schedule.getAssignedOfficer() != null
                        ? schedule.getAssignedOfficer().getUserId() : null)
                .plannedDate(schedule.getPlannedDate())
                .status(schedule.getStatus())
                .build();
    }
}
