package com.org.software.audit.controller;

import com.org.software.audit.dto.AuditDtos.AuditResponse;
import com.org.software.audit.service.AuditService;
import com.org.software.common.api.ApiResponse;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1")
public class AuditController {

    private final AuditService auditService;

    public AuditController(AuditService auditService) {
        this.auditService = auditService;
    }

    @GetMapping("/audit")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<AuditResponse>> search(
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false) UUID entityId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<AuditResponse> result = auditService.search(entityType, entityId, page, size);
        return ApiResponse.page(result, result.getContent());
    }

    @GetMapping("/software/{softwareId}/audit")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<AuditResponse>> softwareAudit(
            @PathVariable UUID softwareId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<AuditResponse> result = auditService.search("Software", softwareId, page, size);
        return ApiResponse.page(result, result.getContent());
    }
}
