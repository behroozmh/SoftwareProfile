package com.org.software.audit.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.org.software.audit.dto.AuditDtos.AuditResponse;
import com.org.software.audit.entity.SoftwareAudit;
import com.org.software.audit.repository.SoftwareAuditRepository;
import com.org.software.common.security.CurrentUserProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AuditService {

    private static final Logger log = LoggerFactory.getLogger(AuditService.class);

    private final SoftwareAuditRepository repository;
    private final ObjectMapper objectMapper;
    private final CurrentUserProvider currentUserProvider;

    public AuditService(SoftwareAuditRepository repository, ObjectMapper objectMapper,
                        CurrentUserProvider currentUserProvider) {
        this.repository = repository;
        this.objectMapper = objectMapper;
        this.currentUserProvider = currentUserProvider;
    }

    @Transactional
    public void record(String entityType, UUID entityId, String action, Object oldValues, Object newValues) {
        SoftwareAudit audit = new SoftwareAudit();
        audit.setEntityType(entityType);
        audit.setEntityId(entityId);
        audit.setAction(action);
        audit.setOldValues(toJson(oldValues));
        audit.setNewValues(toJson(newValues));
        audit.setChangedBy(currentUserProvider.username());
        audit.setChangedDate(LocalDateTime.now());
        repository.save(audit);
    }

    @Transactional(readOnly = true)
    public Page<AuditResponse> search(String entityType, UUID entityId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<SoftwareAudit> result;
        if (entityType != null && !entityType.isBlank() && entityId != null) {
            result = repository.findByEntityTypeAndEntityIdOrderByChangedDateDesc(entityType, entityId, pageable);
        } else if (entityType != null && !entityType.isBlank()) {
            result = repository.findByEntityTypeOrderByChangedDateDesc(entityType, pageable);
        } else {
            result = repository.findAllByOrderByChangedDateDesc(pageable);
        }
        return result.map(this::toResponse);
    }

    private AuditResponse toResponse(SoftwareAudit audit) {
        return new AuditDtosMapper(objectMapper).map(audit);
    }

    private String toJson(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception ex) {
            log.warn("Could not serialize audit value", ex);
            return "\"<unserializable>\"";
        }
    }

    private static final class AuditDtosMapper {
        private final ObjectMapper objectMapper;

        private AuditDtosMapper(ObjectMapper objectMapper) {
            this.objectMapper = objectMapper;
        }

        private AuditResponse map(SoftwareAudit audit) {
            return new AuditResponse(
                    audit.getId(),
                    audit.getEntityType(),
                    audit.getEntityId(),
                    audit.getAction(),
                    readTree(audit.getOldValues()),
                    readTree(audit.getNewValues()),
                    audit.getChangedBy(),
                    audit.getChangedDate()
            );
        }

        private JsonNode readTree(String json) {
            if (json == null) {
                return null;
            }
            try {
                return objectMapper.readTree(json);
            } catch (Exception ex) {
                return objectMapper.getNodeFactory().textNode(json);
            }
        }
    }
}
