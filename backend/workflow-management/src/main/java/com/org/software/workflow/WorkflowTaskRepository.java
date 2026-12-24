package com.org.software.workflow;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Repository for WorkflowTask entities.
 */
@Repository
public interface WorkflowTaskRepository extends JpaRepository<WorkflowTask, Long> {

    List<WorkflowTask> findByWorkflowId(Long workflowId);

    List<WorkflowTask> findByStatus(String status);

    WorkflowTask findByTitle(String title);

    List<WorkflowTask> findByStatusAndDueDateBefore(String status, LocalDate dueDate);
}