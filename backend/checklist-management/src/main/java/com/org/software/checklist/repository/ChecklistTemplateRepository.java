package com.org.software.checklist.repository;

import com.org.software.checklist.entity.ChecklistTemplate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ChecklistTemplateRepository extends JpaRepository<ChecklistTemplate, UUID> {

    Optional<ChecklistTemplate> findByIdAndIsActiveTrue(UUID id);

    long countByIsActiveTrue();

    Page<ChecklistTemplate> findByIsActiveTrue(Pageable pageable);
}
