package com.org.software.infrastructure.controller;

import com.org.software.common.api.ApiResponse;
import com.org.software.infrastructure.dto.InfrastructureDtos.ApiItemResponse;
import com.org.software.infrastructure.dto.InfrastructureDtos.ApiRequest;
import com.org.software.infrastructure.dto.InfrastructureDtos.DatabaseRequest;
import com.org.software.infrastructure.dto.InfrastructureDtos.DatabaseResponse;
import com.org.software.infrastructure.dto.InfrastructureDtos.EnvironmentRequest;
import com.org.software.infrastructure.dto.InfrastructureDtos.EnvironmentResponse;
import com.org.software.infrastructure.dto.InfrastructureDtos.EnvironmentServerLinkRequest;
import com.org.software.infrastructure.dto.InfrastructureDtos.InfrastructureResponse;
import com.org.software.infrastructure.dto.InfrastructureDtos.LinkedServerResponse;
import com.org.software.infrastructure.dto.InfrastructureDtos.ServerRequest;
import com.org.software.infrastructure.dto.InfrastructureDtos.ServerResponse;
import com.org.software.infrastructure.service.InfrastructureService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/v1/infrastructure")
@Tag(name = "Infrastructure Management", description = "محیط‌ها، سرورها، پایگاه‌های داده و APIهای نرم‌افزار")
public class InfrastructureController {

    private final InfrastructureService infrastructureService;

    public InfrastructureController(InfrastructureService infrastructureService) {
        this.infrastructureService = infrastructureService;
    }

    @GetMapping("/{softwareId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "دریافت محیط‌ها و سرورهای استقرار نرم‌افزار")
    public ApiResponse<InfrastructureResponse> get(@PathVariable UUID softwareId) {
        return ApiResponse.ok(infrastructureService.getInfrastructure(softwareId));
    }

    @PostMapping("/environments")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','ARCHITECT','SOFTWARE_OWNER')")
    @Operation(summary = "ایجاد محیط جدید")
    public ApiResponse<EnvironmentResponse> createEnvironment(@Valid @RequestBody EnvironmentRequest request) {
        return ApiResponse.created(infrastructureService.createEnvironment(request));
    }

    @PostMapping("/servers")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','ARCHITECT')")
    @Operation(summary = "ثبت سرور جدید")
    public ApiResponse<ServerResponse> createServer(@Valid @RequestBody ServerRequest request) {
        return ApiResponse.created(infrastructureService.createServer(request));
    }

    @PostMapping("/environments/{environmentId}/servers")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','ARCHITECT')")
    @Operation(summary = "اتصال سرور به محیط")
    public ApiResponse<LinkedServerResponse> linkServer(@PathVariable UUID environmentId,
                                                        @Valid @RequestBody EnvironmentServerLinkRequest request) {
        return ApiResponse.created(infrastructureService.linkServer(environmentId, request));
    }

    @PostMapping("/databases")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','ARCHITECT','SOFTWARE_OWNER')")
    @Operation(summary = "ثبت پایگاه داده نرم‌افزار")
    public ApiResponse<DatabaseResponse> createDatabase(@Valid @RequestBody DatabaseRequest request) {
        return ApiResponse.created(infrastructureService.createDatabase(request));
    }

    @PostMapping("/apis")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','ARCHITECT','SOFTWARE_OWNER')")
    @Operation(summary = "ثبت API نرم‌افزار")
    public ApiResponse<ApiItemResponse> createApi(@Valid @RequestBody ApiRequest request) {
        return ApiResponse.created(infrastructureService.createApi(request));
    }
}
