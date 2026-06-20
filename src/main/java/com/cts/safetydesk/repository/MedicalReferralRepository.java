package com.cts.safetydesk.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.cts.safetydesk.entity.MedicalReferral;

@Repository
public interface MedicalReferralRepository
        extends JpaRepository<MedicalReferral, Long>, JpaSpecificationExecutor<MedicalReferral> {
}