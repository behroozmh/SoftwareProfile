package com.org.software.infrastructure.entity;

import com.org.software.common.entity.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "server")
@Getter
@Setter
@NoArgsConstructor
public class Server extends AuditableEntity {

    @Column(nullable = false, length = 200)
    private String hostname;

    @Column(name = "ip_address", length = 100)
    private String ipAddress;

    @Column(length = 100)
    private String cpu;

    @Column(length = 100)
    private String ram;

    @Column(length = 100)
    private String storage;

    @Column(name = "operating_system", length = 150)
    private String operatingSystem;

    private Integer port;

    @Column(length = 200)
    private String domain;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
}
