package com.org.software.technology.entity;

import com.org.software.common.entity.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "technology_catalog")
@Getter
@Setter
@NoArgsConstructor
public class TechnologyCatalog extends AuditableEntity {

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 50)
    private String category;

    @Column(name = "recommended_version", length = 50)
    private String recommendedVersion;

    @Column(name = "support_status", length = 50)
    private String supportStatus;

    @Column(name = "end_of_support_date")
    private LocalDate endOfSupportDate;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
}
