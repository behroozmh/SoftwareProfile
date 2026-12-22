package com.org.software.checklist.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public final class ChecklistDtos {

    private ChecklistDtos() {
    }

    public record OptionRequest(
            @NotBlank @Size(max = 500) String optionText,
            BigDecimal score,
            Integer displayOrder
    ) {
    }

    public record QuestionRequest(
            @NotBlank String questionText,
            @NotBlank @Size(max = 50) String answerType,
            Boolean isRequired,
            @DecimalMin("0.0") BigDecimal weight,
            String acceptanceCriteria,
            @Size(max = 100) String responsibleRole,
            UUID dependsOnQuestionId,
            Integer displayOrder,
            List<@Valid OptionRequest> options
    ) {
    }

    public record CategoryRequest(
            @Size(max = 50) String code,
            @NotBlank @Size(max = 200) String title,
            String description,
            Integer displayOrder,
            List<@Valid QuestionRequest> questions
    ) {
    }

    public record TemplateRequest(
            @NotBlank @Size(max = 200) String title,
            String description,
            List<@Valid CategoryRequest> categories
    ) {
    }

    public record NewVersionRequest(
            String description
    ) {
    }

    public record OptionResponse(
            UUID id,
            String optionText,
            BigDecimal score,
            Integer displayOrder
    ) {
    }

    public record QuestionResponse(
            UUID id,
            UUID categoryId,
            String questionText,
            String answerType,
            Boolean isRequired,
            BigDecimal weight,
            String acceptanceCriteria,
            String responsibleRole,
            UUID dependsOnQuestionId,
            Integer displayOrder,
            List<OptionResponse> options
    ) {
    }

    public record CategoryResponse(
            UUID id,
            String code,
            String title,
            String description,
            Integer displayOrder,
            List<QuestionResponse> questions
    ) {
    }

    public record TemplateResponse(
            UUID id,
            String title,
            String description,
            Integer version,
            Boolean isActive,
            LocalDateTime createdDate,
            LocalDateTime lastModifiedDate
    ) {
    }

    public record TemplateDetailResponse(
            UUID id,
            UUID templateVersionId,
            Integer versionNumber,
            String title,
            String description,
            Boolean isActive,
            LocalDateTime createdDate,
            List<CategoryResponse> categories
    ) {
    }

    public record TemplateVersionResponse(
            UUID id,
            UUID templateId,
            Integer versionNumber,
            String description,
            Boolean isActive,
            LocalDateTime createdDate,
            List<CategoryResponse> categories
    ) {
    }

    public record InstanceRequest(
            @NotNull UUID softwareId,
            UUID templateId,
            UUID templateVersionId
    ) {
    }

    public record InstanceResponse(
            UUID id,
            UUID softwareId,
            UUID templateId,
            UUID templateVersionId,
            Integer versionNumber,
            String status,
            BigDecimal totalScore,
            String assessedBy,
            LocalDateTime assessedDate,
            String approvedBy,
            LocalDateTime approvedDate,
            LocalDateTime createdDate,
            LocalDateTime lastModifiedDate
    ) {
    }

    public record ResponseRequest(
            @NotNull UUID questionId,
            String answerText,
            @Size(max = 500) String answerFile,
            @Size(max = 50) String status,
            BigDecimal score
    ) {
    }

    public record ResponseResponse(
            UUID id,
            UUID instanceId,
            UUID questionId,
            String answerText,
            String answerFile,
            String status,
            BigDecimal score,
            String assessedBy,
            LocalDateTime assessedDate,
            LocalDateTime createdDate,
            LocalDateTime lastModifiedDate
    ) {
    }

    public record EvidenceResponse(
            UUID id,
            UUID responseId,
            UUID documentVersionId,
            String fileName,
            String fileType,
            Long fileSize,
            String description,
            String uploadedBy,
            LocalDateTime uploadedDate
    ) {
    }

    public record CategoryScoreResponse(
            UUID categoryId,
            String categoryCode,
            String categoryTitle,
            BigDecimal score,
            BigDecimal totalWeight,
            int questionCount
    ) {
    }

    public record ScoreResponse(
            UUID instanceId,
            BigDecimal overallScore,
            BigDecimal totalWeight,
            String status,
            List<CategoryScoreResponse> categoryScores
    ) {
    }
}
