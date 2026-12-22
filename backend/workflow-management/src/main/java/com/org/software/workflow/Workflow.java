package com.org.software.workflow;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.Set;

/**
 * Entity representing a workflow definition or process.
 */
@Entity
@Table(name = "workflows")
public class Workflow {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "status", nullable = false)
    private String status; // e.g., "ACTIVE", "INACTIVE", "ARCHIVED"

    @Column(name = "created_date")
    private LocalDate createdDate;

    @Column(name = "last_executed_date")
    private LocalDate lastExecutedDate;

    @OneToMany(mappedBy = "workflow", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<WorkflowTask> tasks;

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDate getCreatedDate() { return createdDate; }
    public void setCreatedDate(LocalDate createdDate) { this.createdDate = createdDate; }
    public LocalDate getLastExecutedDate() { return lastExecutedDate; }
    public void setLastExecutedDate(LocalDate lastExecutedDate) { this.lastExecutedDate = lastExecutedDate; }
    public Set<WorkflowTask> getTasks() { return tasks; }
    public void setTasks(Set<WorkflowTask> tasks) { this.tasks = tasks; }
}