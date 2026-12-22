package com.org.software.technology.controller;

import com.org.software.common.api.ApiResponse;
import com.org.software.technology.dto.TechnologyDtos.AssignTechnologyRequest;
import com.org.software.technology.dto.TechnologyDtos.SoftwareTechnologyResponse;
import com.org.software.technology.dto.TechnologyDtos.TechnologyRequest;
import com.org.software.technology.dto.TechnologyDtos.TechnologyResponse;
import com.org.software.technology.service.TechnologyService;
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
@RequestMapping("/v1")
@Tag(name = "Technology Management", description = "کاتالوگ فناوری و فناوری‌های مورد استفاده نرم‌افزار")
public class TechnologyController {

    private final TechnologyService technologyService;

    public TechnologyController(TechnologyService technologyService) {
        this.technologyService = technologyService;
    }

    @GetMapping("/technology/catalog")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "فهرست کاتالوگ فناوری‌ها")
    public ApiResponse<List<TechnologyResponse>> listCatalog(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<TechnologyResponse> result = technologyService.listCatalog(category, name, page, size);
        return ApiResponse.page(result, result.getContent());
    }

    @GetMapping("/technology/catalog/{id}")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<TechnologyResponse> get(@PathVariable UUID id) {
        return ApiResponse.ok(technologyService.get(id));
    }

    @PostMapping("/technology/catalog")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','ARCHITECT','ANALYST')")
    @Operation(summary = "ثبت فناوری جدید در کاتالوگ")
    public ApiResponse<TechnologyResponse> create(@Valid @RequestBody TechnologyRequest request) {
        return ApiResponse.created(technologyService.create(request));
    }

    @PutMapping("/technology/catalog/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','ARCHITECT','ANALYST')")
    public ApiResponse<TechnologyResponse> update(@PathVariable UUID id,
                                                  @Valid @RequestBody TechnologyRequest request) {
        return ApiResponse.ok(technologyService.update(id, request));
    }

    @DeleteMapping("/technology/catalog/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','ARCHITECT')")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        technologyService.softDelete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/software/{softwareId}/technologies")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<SoftwareTechnologyResponse>> softwareTechnologies(@PathVariable UUID softwareId) {
        return ApiResponse.ok(technologyService.listSoftwareTechnologies(softwareId));
    }

    @PostMapping("/software/{softwareId}/technologies")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','ARCHITECT','ANALYST','SOFTWARE_OWNER')")
    @Operation(summary = "ثبت فناوری استفاده‌شده در نرم‌افزار")
    public ApiResponse<SoftwareTechnologyResponse> assign(@PathVariable UUID softwareId,
                                                          @Valid @RequestBody AssignTechnologyRequest request) {
        return ApiResponse.created(technologyService.assign(softwareId, request));
    }
}
