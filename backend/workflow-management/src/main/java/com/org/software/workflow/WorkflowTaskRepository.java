package com.org.software.workflow;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for WorkflowTask entities.
 */
@Repository
public interface WorkflowTaskRepository extends JpaRepository<WorkflowTask, Long> {

    List<WorkflowTask> findByWorkflowId(Long workflowId);

    List<WorkflowTask> findByStatus(String status);

    WorkflowTask findByTitle(String title);
}