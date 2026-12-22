package com.org.software.identity.controller;

import com.org.software.common.api.ApiResponse;
import com.org.software.identity.dto.IdentityDtos.LoginRequest;
import com.org.software.identity.dto.IdentityDtos.UserResponse;
import com.org.software.identity.service.IdentityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/auth")
@Tag(name = "Authentication", description = "احراز هویت از طریق SSO و توکن Opaque")
public class AuthController {

    private final IdentityService identityService;

    public AuthController(IdentityService identityService) {
        this.identityService = identityService;
    }

    @PostMapping("/login")
    @Operation(summary = "ورود از طریق SSO با توکن Opaque")
    public ApiResponse<UserResponse> login(@RequestBody(required = false) LoginRequest request) {
        return ApiResponse.ok(identityService.login(request));
    }

    @PostMapping("/logout")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "خروج از سامانه")
    public ApiResponse<Void> logout() {
        SecurityContextHolder.clearContext();
        return ApiResponse.ok(null);
    }
}
