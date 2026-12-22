package com.org.software.checklist.entity;

import com.org.software.common.entity.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "checklist_instance")
@Getter
@Setter
@NoArgsConstructor
public class ChecklistInstance extends AuditableEntity {

    @Column(name = "software_id", nullable = false)
    private UUID softwareId;

    @Column(name = "template_version_id", nullable = false)
    private UUID templateVersionId;

    @Column(nullable = false, length = 50)
    private String status = "تکمیل نشده";

    @Column(name = "total_score", precision = 5, scale = 2)
    private BigDecimal totalScore;

    @Column(name = "assessed_by", length = 100)
    private String assessedBy;

    @Column(name = "assessed_date")
    private LocalDateTime assessedDate;

    @Column(name = "approved_by", length = 100)
    private String approvedBy;

    @Column(name = "approved_date")
    private LocalDateTime approvedDate;
}
