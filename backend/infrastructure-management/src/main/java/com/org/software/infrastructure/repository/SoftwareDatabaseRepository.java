package com.org.software.infrastructure.repository;

import com.org.software.infrastructure.entity.SoftwareDatabase;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SoftwareDatabaseRepository extends JpaRepository<SoftwareDatabase, UUID> {

    List<SoftwareDatabase> findBySoftwareIdAndIsActiveTrueOrderByCreatedDateAsc(UUID softwareId);
}
