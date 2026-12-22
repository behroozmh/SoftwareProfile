package com.org.software.checklist.entity;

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
@Table(name = "checklist_evidence")
@Getter
@Setter
@NoArgsConstructor
public class ChecklistEvidence extends AuditableEntity {

    @Column(name = "response_id", nullable = false)
    private UUID responseId;

    @Column(name = "document_version_id", nullable = false)
    private UUID documentVersionId;

    @Column(columnDefinition = "text")
    private String description;

    @Column(name = "uploaded_by", length = 100)
    private String uploadedBy;

    @Column(name = "uploaded_date")
    private LocalDateTime uploadedDate;
}
