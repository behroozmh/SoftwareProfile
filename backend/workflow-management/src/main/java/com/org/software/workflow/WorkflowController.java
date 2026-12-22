package com.org.software.workflow;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/workflow")
public class WorkflowController {

    @Autowired
    private WorkflowService workflowService;

    @PostMapping("/create")
    public ResponseEntity<Workflow> createWorkflow(@RequestParam String name,
                                                 @RequestParam(required = false) String description,
                                                 @RequestParam String status) {
        Workflow workflow = workflowService.createWorkflow(name, description, status);
        return ResponseEntity.ok(workflow);
    }

    @PostMapping("/{workflowId}/schedule-review")
    public ResponseEntity<WorkflowTask> schedulePeriodicReview(@PathVariable Long workflowId,
                                                               @RequestParam int reviewIntervalDays,
                                                               @RequestParam String reviewTitle,
                                                               @RequestParam String assignedTo) {
        WorkflowTask task = workflowService.schedulePeriodicReview(workflowId, reviewIntervalDays, reviewTitle, assignedTo);
        if (task == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(task);
    }

    @GetMapping("/{workflowId}/overdue-tasks")
    public ResponseEntity<List<WorkflowTask>> getOverdueTasks(@PathVariable Long workflowId) {
        List<WorkflowTask> tasks = workflowService.getOverdueTasks();
        return ResponseEntity.ok(tasks);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<Workflow> updateWorkflow(@PathVariable Long id,
                                                 @RequestParam String name,
                                                 @RequestParam(required = false) String description,
                                                 @RequestParam String status) {
        Workflow workflow = workflowService.updateWorkflow(id, name, description, status);
        if (workflow == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(workflow);
    }

    @GetMapping("/all")
    public ResponseEntity<List<Workflow>> getAllWorkflows() {
        List<Workflow> workflows = workflowService.getAllWorkflows();
        return ResponseEntity.ok(workflows);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Workflow>> getWorkflowsByStatus(@PathVariable String status) {
        List<Workflow> workflows = workflowService.getWorkflowsByStatus(status);
        return ResponseEntity.ok(workflows);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Workflow> getWorkflowById(@PathVariable Long id) {
        Workflow workflow = workflowService.getWorkflowById(id);
        if (workflow == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(workflow);
    }

    @PostMapping("/{workflowId}/create-task")
    public ResponseEntity<WorkflowTask> createTask(@PathVariable Long workflowId,
                                                 @RequestParam String title,
                                                 @RequestParam(required = false) String description,
                                                 @RequestParam(required = false) String assignedTo,
                                                 @RequestParam(required = false) String status,
                                                 @RequestParam(required = false) String priority) {
        WorkflowTask task = workflowService.createTask(workflowId, title, description, assignedTo, status, priority);
        if (task == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(task);
    }

    @GetMapping("/{workflowId}/tasks")
    public ResponseEntity<List<WorkflowTask>> getTasksByWorkflow(@PathVariable Long workflowId) {
        List<WorkflowTask> tasks = workflowService.getTasksByWorkflow(workflowId);
        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/tasks/status/{status}")
    public ResponseEntity<List<WorkflowTask>> getTasksByStatus(@PathVariable String status) {
        List<WorkflowTask> tasks = workflowService.getTasksByStatus(status);
        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/tasks/{id}")
    public ResponseEntity<WorkflowTask> getTaskById(@PathVariable Long id) {
        WorkflowTask task = workflowService.getTaskById(id);
        if (task == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(task);
    }

    @DeleteMapping("/tasks/delete/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        workflowService.deleteTask(id);
        return ResponseEntity.ok().build();
    }
}