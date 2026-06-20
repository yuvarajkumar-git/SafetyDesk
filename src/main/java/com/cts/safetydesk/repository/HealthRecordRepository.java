package com.cts.safetydesk.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.cts.safetydesk.entity.HealthRecord;

@Repository
public interface HealthRecordRepository
        extends JpaRepository<HealthRecord, Long>, JpaSpecificationExecutor<HealthRecord> {
}