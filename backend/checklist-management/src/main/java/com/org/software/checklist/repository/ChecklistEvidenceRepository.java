package com.org.software.checklist.repository;

import com.org.software.checklist.entity.ChecklistEvidence;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ChecklistEvidenceRepository extends JpaRepository<ChecklistEvidence, UUID> {

    List<ChecklistEvidence> findByResponseIdOrderByUploadedDateDesc(UUID responseId);
}
