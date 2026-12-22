package com.org.software.identity.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class IdentityDtos {

    private IdentityDtos() {
    }

    public record LoginRequest(
            String token,
            String username
    ) {
    }

    public record UserResponse(
            UUID id,
            String username,
            String email,
            String displayName,
            Boolean isActive,
            Set<String> roles
    ) {
    }

    public record RoleRequest(
            @NotBlank @Size(max = 50) String code,
            @NotBlank @Size(max = 100) String nameFa,
            String description
    ) {
    }

    public record RoleResponse(
            UUID id,
            String code,
            String nameFa,
            String description,
            Boolean isActive
    ) {
    }

    public record AccessGrantRequest(
            @NotNull UUID userId,
            @NotBlank @Size(max = 30) String accessLevel
    ) {
    }

    public record AccessGrantBatchRequest(
            @NotEmpty @Valid List<AccessGrantRequest> grants
    ) {
    }

    public record AccessResponse(
            UUID id,
            UUID softwareId,
            UUID userId,
            String username,
            String accessLevel
    ) {
    }
}
