package com.org.software.workflow;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Service layer for Workflow management.
 */
@Service
public class WorkflowService {

    @Autowired
    private WorkflowRepository workflowRepository;

    @Autowired
    private WorkflowTaskRepository taskRepository;

    public Workflow createWorkflow(String name, String description, String status) {
        Workflow workflow = new Workflow();
        workflow.setName(name);
        workflow.setDescription(description);
        workflow.setStatus(status);
        workflow.setCreatedDate(LocalDate.now());
        return workflowRepository.save(workflow);
    }

    /**
     * Schedule a periodic review for a workflow.
     * @param workflowId The workflow to schedule review for
     * @param reviewIntervalDays Interval in days between reviews
     * @param reviewTitle Title for the review task
     * @param assignedTo User or role assigned to review
     */
    public WorkflowTask schedulePeriodicReview(Long workflowId, int reviewIntervalDays,
                                               String reviewTitle, String assignedTo) {
        Workflow workflow = workflowRepository.findById(workflowId).orElse(null);
        if (workflow == null) return null;

        WorkflowTask reviewTask = new WorkflowTask();
        reviewTask.setTitle(reviewTitle);
        reviewTask.setDescription("Periodic review for workflow: " + workflow.getName());
        reviewTask.setAssignedTo(assignedTo);
        reviewTask.setStatus("PENDING");
        reviewTask.setPriority("HIGH");
        reviewTask.setDueDate(LocalDate.now().plusDays(reviewIntervalDays));
        reviewTask.setWorkflow(workflow);

        return taskRepository.save(reviewTask);
    }

    /**
     * Get overdue tasks for periodic reviews.
     * @return List of tasks whose due date has passed
     */
    public List<WorkflowTask> getOverdueTasks() {
        return taskRepository.findByStatusAndDueDateBefore("PENDING", LocalDate.now());
    }

    public Workflow updateWorkflow(Long id, String name, String description, String status) {
        Optional<Workflow> optional = workflowRepository.findById(id);
        if (optional.isPresent()) {
            Workflow workflow = optional.get();
            workflow.setName(name);
            workflow.setDescription(description);
            workflow.setStatus(status);
            return workflowRepository.save(workflow);
        }
        return null;
    }

    public List<Workflow> getAllWorkflows() {
        return workflowRepository.findAll();
    }

    public List<Workflow> getWorkflowsByStatus(String status) {
        return workflowRepository.findByStatus(status);
    }

    public Workflow getWorkflowById(Long id) {
        return workflowRepository.findById(id).orElse(null);
    }

    public void deleteWorkflow(Long id) {
        workflowRepository.deleteById(id);
    }

    public WorkflowTask createTask(Long workflowId, String title, String description,
                                   String assignedTo, String status, String priority) {
        Workflow workflow = workflowRepository.findById(workflowId).orElse(null);
        if (workflow == null) return null;

        WorkflowTask task = new WorkflowTask();
        task.setTitle(title);
        task.setDescription(description);
        task.setAssignedTo(assignedTo);
        task.setStatus(status);
        task.setPriority(priority);
        task.setDueDate(LocalDate.now());
        task.setWorkflow(workflow);
        return taskRepository.save(task);
    }

    public WorkflowTask updateTask(Long id, String title, String description,
                                   String assignedTo, String status, String priority) {
        Optional<WorkflowTask> optional = taskRepository.findById(id);
        if (optional.isPresent()) {
            WorkflowTask task = optional.get();
            task.setTitle(title);
            task.setDescription(description);
            task.setAssignedTo(assignedTo);
            task.setStatus(status);
            task.setPriority(priority);
            return taskRepository.save(task);
        }
        return null;
    }

    public List<WorkflowTask> getAllTasks() {
        return taskRepository.findAll();
    }

    public List<WorkflowTask> getTasksByWorkflow(Long workflowId) {
        return taskRepository.findByWorkflowId(workflowId);
    }

    public List<WorkflowTask> getTasksByStatus(String status) {
        return taskRepository.findByStatus(status);
    }

    public WorkflowTask getTaskById(Long id) {
        return taskRepository.findById(id).orElse(null);
    }

    public void deleteTask(Long id) {
        taskRepository.deleteById(id);
    }
}