package com.org.software.risk;

import jakarta.persistence.*;
import com.org.software.software.entity.Software;
import java.time.LocalDate;

/**
 * Entity representing a risk item with risk score.
 */
@Entity
@Table(name = "risks")
public class Risk {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "risk_score", nullable = false)
    private Double riskScore; // 0.0 to 1.0 or 1 to 10 scale

    @Column(name = "category")
    private String category; // e.g., "technical", "security", "performance"

    @Column(name = "status", nullable = false)
    private String status; // e.g., "open", "mitigated", "closed"

    @Column(name = "detected_date")
    private LocalDate detectedDate;

    @Column(name = "mitigation_date")
    private LocalDate mitigationDate;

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
    public Double getRiskScore() { return riskScore; }
    public void setRiskScore(Double riskScore) { this.riskScore = riskScore; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDate getDetectedDate() { return detectedDate; }
    public void setDetectedDate(LocalDate detectedDate) { this.detectedDate = detectedDate; }
    public LocalDate getMitigationDate() { return mitigationDate; }
    public void setMitigationDate(LocalDate mitigationDate) { this.mitigationDate = mitigationDate; }
    public Software getSoftware() { return software; }
    public void setSoftware(Software software) { this.software = software; }
}