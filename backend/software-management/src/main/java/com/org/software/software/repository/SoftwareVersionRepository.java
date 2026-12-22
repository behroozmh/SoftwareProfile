package com.org.software.software.repository;

import com.org.software.software.entity.SoftwareVersion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SoftwareVersionRepository extends JpaRepository<SoftwareVersion, UUID> {

    List<SoftwareVersion> findBySoftwareIdAndIsActiveTrueOrderByCreatedDateDesc(UUID softwareId);

    boolean existsBySoftwareIdAndVersionNumberAndIsActiveTrue(UUID softwareId, String versionNumber);
}
