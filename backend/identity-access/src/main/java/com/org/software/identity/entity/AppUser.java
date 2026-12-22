package com.org.software.identity.entity;

import com.org.software.common.entity.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class AppUser extends AuditableEntity {

    @Column(nullable = false, unique = true, length = 100)
    private String username;

    @Column(length = 200)
    private String email;

    @Column(name = "display_name", length = 200)
    private String displayName;

    @Column(name = "external_id", unique = true, length = 200)
    private String externalId;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
}
