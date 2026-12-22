package com.org.software.checklist.repository;

import com.org.software.checklist.entity.ChecklistInstance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ChecklistInstanceRepository extends JpaRepository<ChecklistInstance, UUID> {

    List<ChecklistInstance> findBySoftwareIdOrderByCreatedDateDesc(UUID softwareId);
}
