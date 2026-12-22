package com.org.software.infrastructure.repository;

import com.org.software.infrastructure.entity.SoftwareEnvironment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SoftwareEnvironmentRepository extends JpaRepository<SoftwareEnvironment, UUID> {

    Optional<SoftwareEnvironment> findByIdAndIsActiveTrue(UUID id);

    List<SoftwareEnvironment> findBySoftwareIdAndIsActiveTrueOrderByCreatedDateAsc(UUID softwareId);

    boolean existsBySoftwareIdAndEnvironmentNameIgnoreCaseAndIsActiveTrue(UUID softwareId, String environmentName);
}
