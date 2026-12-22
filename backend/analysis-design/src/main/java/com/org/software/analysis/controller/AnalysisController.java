package com.org.software.analysis.controller;

import com.org.software.analysis.dto.AnalysisDtos.AnalysisDocumentLinkRequest;
import com.org.software.analysis.dto.AnalysisDtos.AnalysisDocumentLinkResponse;
import com.org.software.analysis.dto.AnalysisDtos.AnalysisOverviewResponse;
import com.org.software.analysis.dto.AnalysisDtos.AnalysisSectionResponse;
import com.org.software.analysis.dto.AnalysisDtos.AnalysisUpdateRequest;
import com.org.software.analysis.service.AnalysisService;
import com.org.software.common.api.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/v1/analysis")
@Tag(name = "Analysis and Design", description = "فرم‌های تحلیل و طراحی در ۱۱ دسته‌بندی")
public class AnalysisController {

    private final AnalysisService analysisService;

    public AnalysisController(AnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    @GetMapping("/{softwareId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "دریافت همه دسته‌بندی‌های تحلیل و طراحی")
    public ApiResponse<AnalysisOverviewResponse> get(@PathVariable UUID softwareId) {
        return ApiResponse.ok(analysisService.getOverview(softwareId));
    }

    @PutMapping("/{softwareId}/{category}")
    @PreAuthorize("hasAnyRole('ADMIN','ANALYST','ARCHITECT','SOFTWARE_OWNER')")
    @Operation(summary = "به‌روزرسانی محتوای یک دسته‌بندی تحلیل و طراحی")
    public ApiResponse<AnalysisSectionResponse> update(@PathVariable UUID softwareId,
                                                       @PathVariable String category,
                                                       @RequestBody AnalysisUpdateRequest request) {
        return ApiResponse.ok(analysisService.updateSection(softwareId, category, request));
    }

    @PostMapping("/{softwareId}/documents")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','ANALYST','ARCHITECT','SOFTWARE_OWNER')")
    @Operation(summary = "لینک مستند به دسته‌بندی تحلیل و طراحی")
    public ApiResponse<AnalysisDocumentLinkResponse> linkDocument(
            @PathVariable UUID softwareId,
            @Valid @RequestBody AnalysisDocumentLinkRequest request) {
        return ApiResponse.created(analysisService.linkDocument(softwareId, request));
    }
}
