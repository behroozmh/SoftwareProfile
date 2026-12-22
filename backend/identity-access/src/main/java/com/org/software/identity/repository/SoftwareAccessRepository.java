package com.org.software.identity.repository;

import com.org.software.identity.entity.SoftwareAccess;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SoftwareAccessRepository extends JpaRepository<SoftwareAccess, UUID> {

    List<SoftwareAccess> findBySoftwareId(UUID softwareId);

    Optional<SoftwareAccess> findBySoftwareIdAndUserId(UUID softwareId, UUID userId);
}
