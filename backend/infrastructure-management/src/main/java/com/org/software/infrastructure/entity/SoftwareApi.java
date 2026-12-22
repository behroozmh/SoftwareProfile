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
@Table(name = "software_api")
@Getter
@Setter
@NoArgsConstructor
public class SoftwareApi extends AuditableEntity {

    @Column(name = "software_id", nullable = false)
    private UUID softwareId;

    @Column(name = "api_name", nullable = false, length = 200)
    private String apiName;

    @Column(length = 20)
    private String direction;

    @Column(length = 50)
    private String protocol;

    @Column(length = 500)
    private String endpoint;

    @Column(columnDefinition = "text")
    private String description;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
}
