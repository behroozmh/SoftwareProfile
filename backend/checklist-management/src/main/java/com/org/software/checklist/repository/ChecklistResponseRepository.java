package com.org.software.checklist.repository;

import com.org.software.checklist.entity.ChecklistResponse;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ChecklistResponseRepository extends JpaRepository<ChecklistResponse, UUID> {

    List<ChecklistResponse> findByInstanceIdOrderByCreatedDateAsc(UUID instanceId);

    Optional<ChecklistResponse> findByInstanceIdAndQuestionId(UUID instanceId, UUID questionId);
}
