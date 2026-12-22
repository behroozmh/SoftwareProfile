package com.org.software.infrastructure.repository;

import com.org.software.infrastructure.entity.EnvironmentServer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EnvironmentServerRepository extends JpaRepository<EnvironmentServer, UUID> {

    List<EnvironmentServer> findByEnvironmentIdAndIsActiveTrue(UUID environmentId);

    Optional<EnvironmentServer> findByEnvironmentIdAndServerIdAndIsActiveTrue(UUID environmentId, UUID serverId);
}
