package com.org.software.software.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public final class SoftwareDtos {

    private SoftwareDtos() {
    }

    public record SoftwareRequest(
            @NotBlank @Size(max = 200) String nameFa,
            @Size(max = 200) String nameEn,
            String description,
            @Size(max = 200) String ownerUnit,
            @Size(max = 200) String productOwner,
            @Size(max = 200) String projectManager,
            @Size(max = 200) String technicalManager,
            @Size(max = 200) String productionTeam,
            LocalDate startDate,
            LocalDate goLiveDate,
            @Size(max = 50) String lifecycleStatus,
            @Size(max = 20) String importanceLevel,
            @Size(max = 20) String sensitivityLevel,
            @Size(max = 100) String businessGroup
    ) {
    }

    public record SoftwareResponse(
            UUID id,
            String code,
            String nameFa,
            String nameEn,
            String description,
            String ownerUnit,
            String productOwner,
            String projectManager,
            String technicalManager,
            String productionTeam,
            LocalDate startDate,
            LocalDate goLiveDate,
            String lifecycleStatus,
            String importanceLevel,
            String sensitivityLevel,
            String businessGroup,
            Boolean isActive,
            Integer version,
            String createdBy,
            LocalDateTime createdDate,
            String lastModifiedBy,
            LocalDateTime lastModifiedDate
    ) {
    }

    public record SoftwareVersionRequest(
            @NotBlank @Size(max = 50) String versionNumber,
            LocalDate releaseDate,
            String changesSummary,
            @Size(max = 50) String lifecycleStatus
    ) {
    }

    public record SoftwareVersionResponse(
            UUID id,
            UUID softwareId,
            String versionNumber,
            LocalDate releaseDate,
            String changesSummary,
            String lifecycleStatus,
            Boolean isActive,
            String createdBy,
            LocalDateTime createdDate
    ) {
    }
}
