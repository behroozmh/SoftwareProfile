package com.org.software.audit.dto;

import com.fasterxml.jackson.databind.JsonNode;

import java.time.LocalDateTime;
import java.util.UUID;

public final class AuditDtos {

    private AuditDtos() {
    }

    public record AuditResponse(
            UUID id,
            String entityType,
            UUID entityId,
            String action,
            JsonNode oldValues,
            JsonNode newValues,
            String changedBy,
            LocalDateTime changedDate
    ) {
    }
}
