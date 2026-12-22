package com.org.software.checklist.repository;

import com.org.software.checklist.entity.ChecklistOption;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ChecklistOptionRepository extends JpaRepository<ChecklistOption, UUID> {

    List<ChecklistOption> findByQuestionIdAndIsActiveTrueOrderByDisplayOrderAsc(UUID questionId);
}
