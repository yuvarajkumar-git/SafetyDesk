package com.cts.safetydesk.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.cts.safetydesk.entity.HazardRecord;

/**
 * Data access for HazardRecord.
 * JpaSpecificationExecutor enables dynamic filtering + pagination (Story 15).
 */
@Repository
public interface HazardRecordRepository
        extends JpaRepository<HazardRecord, Long>, JpaSpecificationExecutor<HazardRecord> {
}