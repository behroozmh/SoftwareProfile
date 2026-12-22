package com.org.software.technology.entity;

import com.org.software.common.entity.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "software_technology")
@Getter
@Setter
@NoArgsConstructor
public class SoftwareTechnology extends AuditableEntity {

    @Column(name = "software_id", nullable = false)
    private UUID softwareId;

    @Column(name = "technology_id", nullable = false)
    private UUID technologyId;

    @Column(name = "version_used", length = 50)
    private String versionUsed;

    @Column(name = "usage_description", columnDefinition = "text")
    private String usageDescription;

    @Column(name = "target_upgrade_version", length = 50)
    private String targetUpgradeVersion;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
}
