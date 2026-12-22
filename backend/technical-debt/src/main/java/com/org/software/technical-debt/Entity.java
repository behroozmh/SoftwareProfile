package com.org.software.technicaldebt;

import jakarta.persistence.*;
import com.org.software.software.entity.Software;
import java.time.LocalDate;

/**
 * Entity representing technical debt items.
 */
@Entity
@Table(name = "technical_debt")
public class TechnicalDebt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "debt_type", nullable = false, length = 50)
    private String debtType; // e.g., "CODE_SMELL", "DUplication", "POOR_DESIGN"

    @Column(name = "severity", nullable = false)
    private String severity; // e.g., "LOW", "MEDIUM", "HIGH", "CRITICAL"

    @Column(name = "estimated_effort")
    private Double estimatedEffort; // person-days

    @Column(name = "technical_score", nullable = false)
    private Double technicalScore; // 0.0 to 1.0 or 1 to 10 scale

    @Column(name = "status", nullable = false)
    private String status; // e.g., "OPEN", "IN_PROGRESS", "RESOLVED"

    @Column(name = "discovered_date")
    private LocalDate discoveredDate;

    @Column(name = "resolution_date")
    private LocalDate resolutionDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "software_id")
    private Software software;

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getDebtType() { return debtType; }
    public void setDebtType(String debtType) { this.debtType = debtType; }
    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }
    public Double getEstimatedEffort() { return estimatedEffort; }
    public void setEstimatedEffort(Double estimatedEffort) { this.estimatedEffort = estimatedEffort; }
    public Double getTechnicalScore() { return technicalScore; }
    public void setTechnicalScore(Double technicalScore) { this.technicalScore = technicalScore; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDate getDiscoveredDate() { return discoveredDate; }
    public void setDiscoveredDate(LocalDate discoveredDate) { this.discoveredDate = discoveredDate; }
    public LocalDate getResolutionDate() { return resolutionDate; }
    public void setResolutionDate(LocalDate resolutionDate) { this.resolutionDate = resolutionDate; }
    public Software getSoftware() { return software; }
    public void setSoftware(Software software) { this.software = software; }
}