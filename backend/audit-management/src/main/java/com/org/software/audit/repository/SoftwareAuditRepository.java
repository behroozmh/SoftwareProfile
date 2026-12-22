package com.org.software.audit.repository;

import com.org.software.audit.entity.SoftwareAudit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SoftwareAuditRepository extends JpaRepository<SoftwareAudit, UUID> {

    Page<SoftwareAudit> findByEntityTypeAndEntityIdOrderByChangedDateDesc(String entityType, UUID entityId, Pageable pageable);

    Page<SoftwareAudit> findByEntityTypeOrderByChangedDateDesc(String entityType, Pageable pageable);

    Page<SoftwareAudit> findAllByOrderByChangedDateDesc(Pageable pageable);
}
