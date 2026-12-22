package com.org.software.software.entity;

import com.org.software.common.entity.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "software_version")
@Getter
@Setter
@NoArgsConstructor
public class SoftwareVersion extends AuditableEntity {

    @Column(name = "software_id", nullable = false)
    private UUID softwareId;

    @Column(name = "version_number", nullable = false, length = 50)
    private String versionNumber;

    @Column(name = "release_date")
    private LocalDate releaseDate;

    @Column(name = "changes_summary", columnDefinition = "text")
    private String changesSummary;

    @Column(name = "lifecycle_status", length = 50)
    private String lifecycleStatus;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
}
