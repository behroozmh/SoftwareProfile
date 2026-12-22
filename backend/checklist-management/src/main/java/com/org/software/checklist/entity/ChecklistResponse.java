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
@Table(name = "checklist_response")
@Getter
@Setter
@NoArgsConstructor
public class ChecklistResponse extends AuditableEntity {

    @Column(name = "instance_id", nullable = false)
    private UUID instanceId;

    @Column(name = "question_id", nullable = false)
    private UUID questionId;

    @Column(name = "answer_text", columnDefinition = "text")
    private String answerText;

    @Column(name = "answer_file", length = 500)
    private String answerFile;

    @Column(length = 50)
    private String status;

    @Column(precision = 5, scale = 2)
    private BigDecimal score;

    @Column(name = "assessed_by", length = 100)
    private String assessedBy;

    @Column(name = "assessed_date")
    private LocalDateTime assessedDate;
}
