package com.org.software.software.entity;

import com.org.software.common.entity.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "software")
@Getter
@Setter
@NoArgsConstructor
public class Software extends AuditableEntity {

    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @Column(name = "name_fa", nullable = false, length = 200)
    private String nameFa;

    @Column(name = "name_en", length = 200)
    private String nameEn;

    @Column(columnDefinition = "text")
    private String description;

    @Column(name = "owner_unit", length = 200)
    private String ownerUnit;

    @Column(name = "product_owner", length = 200)
    private String productOwner;

    @Column(name = "project_manager", length = 200)
    private String projectManager;

    @Column(name = "technical_manager", length = 200)
    private String technicalManager;

    @Column(name = "production_team", length = 200)
    private String productionTeam;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "go_live_date")
    private LocalDate goLiveDate;

    @Column(name = "lifecycle_status", length = 50)
    private String lifecycleStatus = "پیشنهادی";

    @Column(name = "importance_level", length = 20)
    private String importanceLevel;

    @Column(name = "sensitivity_level", length = 20)
    private String sensitivityLevel;

    @Column(name = "business_group", length = 100)
    private String businessGroup;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Version
    @Column(name = "version", nullable = false)
    private Integer version = 1;
}
