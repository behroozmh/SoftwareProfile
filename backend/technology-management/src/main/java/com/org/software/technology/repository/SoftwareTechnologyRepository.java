package com.org.software.technology.repository;

import com.org.software.technology.entity.SoftwareTechnology;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SoftwareTechnologyRepository extends JpaRepository<SoftwareTechnology, UUID> {

    List<SoftwareTechnology> findBySoftwareIdAndIsActiveTrueOrderByCreatedDateDesc(UUID softwareId);

    Optional<SoftwareTechnology> findBySoftwareIdAndTechnologyIdAndIsActiveTrue(UUID softwareId, UUID technologyId);
}
