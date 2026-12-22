package com.org.software.infrastructure.entity;

import com.org.software.common.entity.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "software_environment")
@Getter
@Setter
@NoArgsConstructor
public class SoftwareEnvironment extends AuditableEntity {

    @Column(name = "software_id", nullable = false)
    private UUID softwareId;

    @Column(name = "environment_name", nullable = false, length = 100)
    private String environmentName;

    @Column(name = "environment_type", length = 50)
    private String environmentType;

    @Column(name = "deployment_method", length = 100)
    private String deploymentMethod;

    @Column(name = "service_status", length = 50)
    private String serviceStatus;

    @Column(columnDefinition = "text")
    private String description;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
}
