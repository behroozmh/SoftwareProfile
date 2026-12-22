package com.org.software.identity.controller;

import com.org.software.common.api.ApiResponse;
import com.org.software.identity.dto.IdentityDtos.AccessGrantBatchRequest;
import com.org.software.identity.dto.IdentityDtos.AccessResponse;
import com.org.software.identity.dto.IdentityDtos.RoleRequest;
import com.org.software.identity.dto.IdentityDtos.RoleResponse;
import com.org.software.identity.dto.IdentityDtos.UserResponse;
import com.org.software.identity.service.IdentityService;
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

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1")
@Tag(name = "Identity and Access", description = "کاربران، نقش‌ها و کنترل دسترسی نرم‌افزار")
public class UserController {

    private final IdentityService identityService;

    public UserController(IdentityService identityService) {
        this.identityService = identityService;
    }

    @GetMapping("/users/me")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "اطلاعات کاربر جاری")
    public ApiResponse<UserResponse> me() {
        return ApiResponse.ok(identityService.currentUser());
    }

    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "فهرست کاربران")
    public ApiResponse<List<UserResponse>> users() {
        return ApiResponse.ok(identityService.listUsers());
    }

    @GetMapping("/roles")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "فهرست نقش‌ها")
    public ApiResponse<List<RoleResponse>> roles() {
        return ApiResponse.ok(identityService.listRoles());
    }

    @PostMapping("/roles")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "ایجاد نقش جدید")
    public ApiResponse<RoleResponse> createRole(@Valid @RequestBody RoleRequest request) {
        return ApiResponse.created(identityService.createRole(request));
    }

    @PutMapping("/software/{softwareId}/access")
    @PreAuthorize("hasAnyRole('ADMIN','SOFTWARE_OWNER')")
    @Operation(summary = "تعریف دسترسی کاربران به یک نرم‌افزار")
    public ApiResponse<List<AccessResponse>> grantAccess(@PathVariable UUID softwareId,
                                                         @Valid @RequestBody AccessGrantBatchRequest request) {
        return ApiResponse.ok(identityService.grantAccess(softwareId, request.grants()));
    }
}
