package com.org.software.architecture;

import jakarta.persistence.*;
import java.time.LocalDate;

/**
 * Entity representing a dependency relationship between software modules.
 */
@Entity
@Table(name = "dependencies")
public class Dependency {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "source_module", nullable = false, length = 100)
    private String sourceModule; // The module that depends on another

    @Column(name = "target_module", nullable = false, length = 100)
    private String targetModule; // The module being depended upon

    @Column(name = "dependency_type", nullable = false, length = 50)
    private String dependencyType; // e.g., "API", "DATABASE", "LIBRARY", "SERVICE"

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "impact_analysis")
    private String impactAnalysis; // Analysis of impact if target changes

    @Column(name = "created_date")
    private LocalDate createdDate;

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSourceModule() { return sourceModule; }
    public void setSourceModule(String sourceModule) { this.sourceModule = sourceModule; }
    public String getTargetModule() { return targetModule; }
    public void setTargetModule(String targetModule) { this.targetModule = targetModule; }
    public String getDependencyType() { return dependencyType; }
    public void setDependencyType(String dependencyType) { this.dependencyType = dependencyType; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getImpactAnalysis() { return impactAnalysis; }
    public void setImpactAnalysis(String impactAnalysis) { this.impactAnalysis = impactAnalysis; }
    public LocalDate getCreatedDate() { return createdDate; }
    public void setCreatedDate(LocalDate createdDate) { this.createdDate = createdDate; }
}