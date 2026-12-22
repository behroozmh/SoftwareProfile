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
@Table(name = "environment_server")
@Getter
@Setter
@NoArgsConstructor
public class EnvironmentServer extends AuditableEntity {

    @Column(name = "environment_id", nullable = false)
    private UUID environmentId;

    @Column(name = "server_id", nullable = false)
    private UUID serverId;

    @Column(name = "role_in_environment", length = 100)
    private String roleInEnvironment;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
}
