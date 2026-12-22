package com.org.software.checklist.controller;

import com.org.software.checklist.dto.ChecklistDtos.NewVersionRequest;
import com.org.software.checklist.dto.ChecklistDtos.TemplateDetailResponse;
import com.org.software.checklist.dto.ChecklistDtos.TemplateRequest;
import com.org.software.checklist.dto.ChecklistDtos.TemplateResponse;
import com.org.software.checklist.dto.ChecklistDtos.TemplateVersionResponse;
import com.org.software.checklist.service.ChecklistService;
import com.org.software.common.api.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/checklist/templates")
@Tag(name = "Checklist Templates", description = "قالب و نسخه‌بندی چک‌لیست پویا")
public class ChecklistTemplateController {

    private final ChecklistService checklistService;

    public ChecklistTemplateController(ChecklistService checklistService) {
        this.checklistService = checklistService;
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "فهرست قالب‌های چک‌لیست")
    public ApiResponse<List<TemplateResponse>> list(@RequestParam(defaultValue = "0") int page,
                                                    @RequestParam(defaultValue = "20") int size) {
        Page<TemplateResponse> result = checklistService.listTemplates(page, size);
        return ApiResponse.page(result, result.getContent());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','ANALYST','QA_MANAGER')")
    @Operation(summary = "ایجاد قالب جدید بدون تغییر کد")
    public ApiResponse<TemplateDetailResponse> create(@Valid @RequestBody TemplateRequest request) {
        return ApiResponse.created(checklistService.createTemplate(request));
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "دریافت جزئیات قالب و آخرین نسخه فعال")
    public ApiResponse<TemplateDetailResponse> get(@PathVariable UUID id) {
        return ApiResponse.ok(checklistService.getTemplate(id));
    }

    @GetMapping("/{id}/versions")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "فهرست نسخه‌های قالب")
    public ApiResponse<List<TemplateVersionResponse>> versions(@PathVariable UUID id) {
        return ApiResponse.ok(checklistService.listVersions(id));
    }

    @PostMapping("/{id}/versions")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','ANALYST','QA_MANAGER')")
    @Operation(summary = "ایجاد نسخه جدید قالب بدون تغییر سوابق قبلی")
    public ApiResponse<TemplateVersionResponse> createVersion(@PathVariable UUID id,
                                                              @RequestBody(required = false) NewVersionRequest request) {
        return ApiResponse.created(checklistService.createTemplateVersion(id, request));
    }
}
