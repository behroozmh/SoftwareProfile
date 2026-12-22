package com.org.software.infrastructure.repository;

import com.org.software.infrastructure.entity.SoftwareApi;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SoftwareApiRepository extends JpaRepository<SoftwareApi, UUID> {

    List<SoftwareApi> findBySoftwareIdAndIsActiveTrueOrderByCreatedDateAsc(UUID softwareId);
}
