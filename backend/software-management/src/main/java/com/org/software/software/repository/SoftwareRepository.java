package com.org.software.software.repository;

import com.org.software.software.entity.Software;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

public interface SoftwareRepository extends JpaRepository<Software, UUID>, JpaSpecificationExecutor<Software> {

    Optional<Software> findByIdAndIsActiveTrue(UUID id);

    Optional<Software> findByCode(String code);

    boolean existsByCode(String code);

    boolean existsByIdAndIsActiveTrue(UUID id);
}
