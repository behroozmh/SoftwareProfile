package com.org.software.technology.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public final class TechnologyDtos {

    private TechnologyDtos() {
    }

    public record TechnologyRequest(
            @NotBlank @Size(max = 100) String name,
            @NotBlank @Size(max = 50) String category,
            @Size(max = 50) String recommendedVersion,
            @Size(max = 50) String supportStatus,
            LocalDate endOfSupportDate
    ) {
    }

    public record TechnologyResponse(
            UUID id,
            String name,
            String category,
            String recommendedVersion,
            String supportStatus,
            LocalDate endOfSupportDate,
            Boolean isActive,
            LocalDateTime createdDate
    ) {
    }

    public record AssignTechnologyRequest(
            @NotNull UUID technologyId,
            @Size(max = 50) String versionUsed,
            String usageDescription,
            @Size(max = 50) String targetUpgradeVersion
    ) {
    }

    public record SoftwareTechnologyResponse(
            UUID id,
            UUID softwareId,
            UUID technologyId,
            String technologyName,
            String versionUsed,
            String usageDescription,
            String targetUpgradeVersion,
            LocalDateTime createdDate
    ) {
    }
}
