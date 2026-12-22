package com.org.software.checklist.repository;

import com.org.software.checklist.entity.ChecklistTemplateVersion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ChecklistTemplateVersionRepository extends JpaRepository<ChecklistTemplateVersion, UUID> {

    List<ChecklistTemplateVersion> findByTemplateIdOrderByVersionNumberDesc(UUID templateId);

    Optional<ChecklistTemplateVersion> findByIdAndIsActiveTrue(UUID id);

    Optional<ChecklistTemplateVersion> findFirstByTemplateIdAndIsActiveTrueOrderByVersionNumberDesc(UUID templateId);

    Optional<ChecklistTemplateVersion> findFirstByTemplateIdOrderByVersionNumberDesc(UUID templateId);

    boolean existsByTemplateIdAndVersionNumber(UUID templateId, Integer versionNumber);
}
