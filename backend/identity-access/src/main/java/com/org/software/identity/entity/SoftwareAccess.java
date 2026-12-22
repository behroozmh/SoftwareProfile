package com.org.software.identity.entity;

import com.org.software.common.entity.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "software_access")
@Getter
@Setter
@NoArgsConstructor
public class SoftwareAccess extends AuditableEntity {

    @Column(name = "software_id", nullable = false)
    private UUID softwareId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "access_level", nullable = false, length = 30)
    private String accessLevel = "READ";
}
