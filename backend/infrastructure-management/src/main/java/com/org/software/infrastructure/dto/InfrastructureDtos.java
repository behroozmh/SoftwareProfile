package com.org.software.infrastructure.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public final class InfrastructureDtos {

    private InfrastructureDtos() {
    }

    public record EnvironmentRequest(
            @NotNull UUID softwareId,
            @NotBlank @Size(max = 100) String environmentName,
            @Size(max = 50) String environmentType,
            @Size(max = 100) String deploymentMethod,
            @Size(max = 50) String serviceStatus,
            String description
    ) {
    }

    public record ServerRequest(
            @NotBlank @Size(max = 200) String hostname,
            @Size(max = 100) String ipAddress,
            @Size(max = 100) String cpu,
            @Size(max = 100) String ram,
            @Size(max = 100) String storage,
            @Size(max = 150) String operatingSystem,
            @Min(1) @Max(65535) Integer port,
            @Size(max = 200) String domain
    ) {
    }

    public record EnvironmentServerLinkRequest(
            @NotNull UUID serverId,
            @Size(max = 100) String roleInEnvironment
    ) {
    }

    public record DatabaseRequest(
            @NotNull UUID softwareId,
            @NotBlank @Size(max = 150) String dbName,
            @Size(max = 100) String dbType,
            @Size(max = 50) String dbVersion,
            UUID serverId
    ) {
    }

    public record ApiRequest(
            @NotNull UUID softwareId,
            @NotBlank @Size(max = 200) String apiName,
            @Size(max = 20) String direction,
            @Size(max = 50) String protocol,
            @Size(max = 500) String endpoint,
            String description
    ) {
    }

    public record ServerResponse(
            UUID id,
            String hostname,
            String ipAddress,
            String cpu,
            String ram,
            String storage,
            String operatingSystem,
            Integer port,
            String domain,
            String roleInEnvironment,
            Boolean isActive
    ) {
    }

    public record EnvironmentResponse(
            UUID id,
            UUID softwareId,
            String environmentName,
            String environmentType,
            String deploymentMethod,
            String serviceStatus,
            String description,
            Boolean isActive,
            List<ServerResponse> servers
    ) {
    }

    public record DatabaseResponse(
            UUID id,
            UUID softwareId,
            String dbName,
            String dbType,
            String dbVersion,
            UUID serverId,
            Boolean isActive
    ) {
    }

    public record ApiItemResponse(
            UUID id,
            UUID softwareId,
            String apiName,
            String direction,
            String protocol,
            String endpoint,
            String description,
            Boolean isActive
    ) {
    }

    public record InfrastructureResponse(
            UUID softwareId,
            List<EnvironmentResponse> environments,
            List<ServerResponse> servers,
            List<DatabaseResponse> databases,
            List<ApiItemResponse> apis
    ) {
    }

    public record LinkedServerResponse(
            UUID id,
            UUID environmentId,
            UUID serverId,
            String roleInEnvironment,
            LocalDateTime createdDate
    ) {
    }
}
