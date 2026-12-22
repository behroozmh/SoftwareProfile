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
@Table(name = "software_database")
@Getter
@Setter
@NoArgsConstructor
public class SoftwareDatabase extends AuditableEntity {

    @Column(name = "software_id", nullable = false)
    private UUID softwareId;

    @Column(name = "db_name", nullable = false, length = 150)
    private String dbName;

    @Column(name = "db_type", length = 100)
    private String dbType;

    @Column(name = "db_version", length = 50)
    private String dbVersion;

    @Column(name = "server_id")
    private UUID serverId;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
}
