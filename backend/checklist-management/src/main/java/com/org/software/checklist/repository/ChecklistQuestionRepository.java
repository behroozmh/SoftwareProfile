package com.org.software.checklist.repository;

import com.org.software.checklist.entity.ChecklistQuestion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ChecklistQuestionRepository extends JpaRepository<ChecklistQuestion, UUID> {

    List<ChecklistQuestion> findByTemplateVersionIdAndIsActiveTrueOrderByDisplayOrderAsc(UUID templateVersionId);

    List<ChecklistQuestion> findByCategoryIdAndIsActiveTrueOrderByDisplayOrderAsc(UUID categoryId);

    Optional<ChecklistQuestion> findByIdAndIsActiveTrue(UUID id);
}
