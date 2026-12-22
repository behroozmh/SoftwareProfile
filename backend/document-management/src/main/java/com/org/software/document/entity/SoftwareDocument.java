package com.org.software.document.entity;

import com.org.software.common.entity.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "software_document")
@Getter
@Setter
@NoArgsConstructor
public class SoftwareDocument extends AuditableEntity {

    @Column(name = "software_id", nullable = false)
    private UUID softwareId;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(name = "document_type", length = 50)
    private String documentType;

    @Column(name = "uploaded_by", length = 100)
    private String uploadedBy;

    @Column(name = "upload_date")
    private LocalDateTime uploadDate;

    @Column(name = "approved_by", length = 100)
    private String approvedBy;

    @Column(name = "approved_date")
    private LocalDateTime approvedDate;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
}
