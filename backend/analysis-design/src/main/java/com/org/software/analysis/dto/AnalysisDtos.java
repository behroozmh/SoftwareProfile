package com.org.software.analysis.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public final class AnalysisDtos {

    private AnalysisDtos() {
    }

    public record AnalysisUpdateRequest(
            String content
    ) {
    }

    public record AnalysisSectionResponse(
            String category,
            String title,
            String content,
            String updatedBy,
            LocalDateTime updatedDate,
            List<UUID> documentIds
    ) {
    }

    public record AnalysisOverviewResponse(
            UUID softwareId,
            List<AnalysisSectionResponse> sections
    ) {
    }

    public record AnalysisDocumentLinkRequest(
            @NotBlank String category,
            @NotNull UUID documentId
    ) {
    }

    public record AnalysisDocumentLinkResponse(
            UUID id,
            UUID softwareId,
            String category,
            UUID documentId,
            LocalDateTime createdDate
    ) {
    }
}
