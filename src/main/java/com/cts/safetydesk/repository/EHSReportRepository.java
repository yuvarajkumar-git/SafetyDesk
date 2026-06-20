package com.cts.safetydesk.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.cts.safetydesk.entity.EHSReport;

@Repository
public interface EHSReportRepository extends JpaRepository<EHSReport, Long> {
}