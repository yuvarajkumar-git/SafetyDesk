package com.cts.safetydesk.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.cts.safetydesk.entity.PermitExtension;
import com.cts.safetydesk.enums.ExtensionStatus;

@Repository
public interface PermitExtensionRepository extends JpaRepository<PermitExtension, Long> {

    // renamed: permit is now a relationship -> permit.permitId
    List<PermitExtension> findByPermit_PermitId(Long permitId);

    List<PermitExtension> findByStatus(ExtensionStatus status);

    // renamed: requestedBy is now a relationship -> requestedBy.userId
    List<PermitExtension> findByRequestedBy_UserId(Long requestedById);

}
