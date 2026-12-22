package com.org.software.checklist.repository;

import com.org.software.checklist.entity.ChecklistCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ChecklistCategoryRepository extends JpaRepository<ChecklistCategory, UUID> {

    List<ChecklistCategory> findByTemplateVersionIdAndIsActiveTrueOrderByDisplayOrderAsc(UUID templateVersionId);
}
