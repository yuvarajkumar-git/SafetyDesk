package com.cts.safetydesk.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.cts.safetydesk.entity.InspectionSchedule;
import com.cts.safetydesk.enums.InspectionStatus;

@Repository
public interface InspectionScheduleRepository
        extends JpaRepository<InspectionSchedule, Long>, JpaSpecificationExecutor<InspectionSchedule> {

    // For auto-Missed detection: scheduled inspections whose planned date has passed
    List<InspectionSchedule> findByStatusAndPlannedDateBefore(InspectionStatus status, LocalDate date);
    List<InspectionSchedule> findByStatusAndPlannedDateBetween(
            InspectionStatus status, LocalDate from, LocalDate to);
    
    long countByPlannedDateBetween(LocalDate from, LocalDate to);

    long countByStatusAndPlannedDateBetween(
            InspectionStatus status, LocalDate from, LocalDate to);
    
}
