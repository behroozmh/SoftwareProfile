package com.org.software.infrastructure.repository;

import com.org.software.infrastructure.entity.Server;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ServerRepository extends JpaRepository<Server, UUID> {

    Optional<Server> findByIdAndIsActiveTrue(UUID id);

    List<Server> findByIsActiveTrueOrderByHostnameAsc();
}
