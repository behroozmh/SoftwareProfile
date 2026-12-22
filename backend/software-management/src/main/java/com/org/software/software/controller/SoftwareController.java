package com.org.software.software.controller;

import com.org.software.common.api.ApiResponse;
import com.org.software.software.dto.SoftwareDtos.SoftwareRequest;
import com.org.software.software.dto.SoftwareDtos.SoftwareResponse;
import com.org.software.software.dto.SoftwareDtos.SoftwareVersionRequest;
import com.org.software.software.dto.SoftwareDtos.SoftwareVersionResponse;
import com.org.software.software.service.SoftwareService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/software")
@Tag(name = "Software Management", description = "مدیریت شناسنامه نرم‌افزارها و نسخه‌ها")
public class SoftwareController {

    private final SoftwareService softwareService;

    public SoftwareController(SoftwareService softwareService) {
        this.softwareService = softwareService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','SOFTWARE_OWNER','ANALYST','ARCHITECT')")
    @Operation(summary = "ایجاد شناسنامه نرم‌افزار جدید با کد یکتا")
    public ApiResponse<SoftwareResponse> create(@Valid @RequestBody SoftwareRequest request) {
        return ApiResponse.created(softwareService.create(request));
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "فهرست نرم‌افزارها با فیلتر و صفحه‌بندی")
    public ApiResponse<List<SoftwareResponse>> list(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String ownerUnit,
            @RequestParam(required = false) String lifecycleStatus,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<SoftwareResponse> result = softwareService.list(name, ownerUnit, lifecycleStatus, page, size);
        return ApiResponse.page(result, result.getContent());
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "دریافت جزئیات شناسنامه")
    public ApiResponse<SoftwareResponse> get(@PathVariable UUID id) {
        return ApiResponse.ok(softwareService.get(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SOFTWARE_OWNER','ANALYST','ARCHITECT')")
    @Operation(summary = "به‌روزرسانی شناسنامه")
    public ApiResponse<SoftwareResponse> update(@PathVariable UUID id, @Valid @RequestBody SoftwareRequest request) {
        return ApiResponse.ok(softwareService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SOFTWARE_OWNER')")
    @Operation(summary = "حذف منطقی شناسنامه")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        softwareService.softDelete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/versions")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "فهرست نسخه‌های نرم‌افزار")
    public ApiResponse<List<SoftwareVersionResponse>> versions(@PathVariable UUID id) {
        return ApiResponse.ok(softwareService.versions(id));
    }

    @PostMapping("/{id}/versions")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','SOFTWARE_OWNER','ANALYST','ARCHITECT')")
    @Operation(summary = "افزودن نسخه جدید نرم‌افزار")
    public ApiResponse<SoftwareVersionResponse> addVersion(@PathVariable UUID id,
                                                           @Valid @RequestBody SoftwareVersionRequest request) {
        return ApiResponse.created(softwareService.addVersion(id, request));
    }
}
