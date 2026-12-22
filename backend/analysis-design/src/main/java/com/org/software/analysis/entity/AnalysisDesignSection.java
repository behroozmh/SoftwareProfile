package com.org.software.analysis.entity;

import com.org.software.common.entity.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "analysis_design")
@Getter
@Setter
@NoArgsConstructor
public class AnalysisDesignSection extends AuditableEntity {

    @Column(name = "software_id", nullable = false)
    private UUID softwareId;

    @Column(nullable = false, length = 20)
    private String category;

    @Column(columnDefinition = "text")
    private String content;
}
