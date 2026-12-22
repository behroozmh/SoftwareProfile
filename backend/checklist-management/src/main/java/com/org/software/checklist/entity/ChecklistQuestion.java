package com.org.software.checklist.entity;

import com.org.software.common.entity.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "checklist_question")
@Getter
@Setter
@NoArgsConstructor
public class ChecklistQuestion extends AuditableEntity {

    @Column(name = "template_version_id", nullable = false)
    private UUID templateVersionId;

    @Column(name = "category_id", nullable = false)
    private UUID categoryId;

    @Column(name = "question_text", nullable = false, columnDefinition = "text")
    private String questionText;

    @Column(name = "answer_type", nullable = false, length = 50)
    private String answerType = "boolean";

    @Column(name = "is_required", nullable = false)
    private Boolean isRequired = true;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal weight = BigDecimal.ONE;

    @Column(name = "acceptance_criteria", columnDefinition = "text")
    private String acceptanceCriteria;

    @Column(name = "responsible_role", length = 100)
    private String responsibleRole;

    @Column(name = "depends_on_question_id")
    private UUID dependsOnQuestionId;

    @Column(name = "display_order", nullable = false)
    private Integer displayOrder = 0;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
}
