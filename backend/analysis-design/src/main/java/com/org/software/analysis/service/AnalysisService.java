package com.org.software.analysis.service;

import com.org.software.analysis.dto.AnalysisDtos.AnalysisDocumentLinkRequest;
import com.org.software.analysis.dto.AnalysisDtos.AnalysisDocumentLinkResponse;
import com.org.software.analysis.dto.AnalysisDtos.AnalysisOverviewResponse;
import com.org.software.analysis.dto.AnalysisDtos.AnalysisSectionResponse;
import com.org.software.analysis.dto.AnalysisDtos.AnalysisUpdateRequest;
import com.org.software.analysis.entity.AnalysisDesignDocument;
import com.org.software.analysis.entity.AnalysisDesignSection;
import com.org.software.analysis.repository.AnalysisDesignDocumentRepository;
import com.org.software.analysis.repository.AnalysisDesignSectionRepository;
import com.org.software.audit.service.AuditService;
import com.org.software.common.exception.BadRequestException;
import com.org.software.common.exception.ResourceNotFoundException;
import com.org.software.common.security.CurrentUserProvider;
import com.org.software.document.service.DocumentService;
import com.org.software.software.service.SoftwareLookupService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Service
public class AnalysisService {

    private static final Map<String, String> CATEGORIES;

    static {
        Map<String, String> categories = new LinkedHashMap<>();
        categories.put("BA", "شناخت کسب‌وکار");
        categories.put("RE", "تحلیل نیازمندی‌ها");
        categories.put("PR", "تحلیل فرآیندها");
        categories.put("AR", "طراحی معماری");
        categories.put("MD", "طراحی ماژول‌ها");
        categories.put("DB", "طراحی پایگاه داده");
        categories.put("AP", "طراحی API");
        categories.put("SE", "طراحی امنیت");
        categories.put("UI", "طراحی UI");
        categories.put("TS", "طراحی تست");
        categories.put("DE", "طراحی استقرار");
        CATEGORIES = Collections.unmodifiableMap(categories);
    }

    private final AnalysisDesignSectionRepository sectionRepository;
    private final AnalysisDesignDocumentRepository documentRepository;
    private final SoftwareLookupService softwareLookupService;
    private final DocumentService documentService;
    private final AuditService auditService;
    private final CurrentUserProvider currentUserProvider;

    public AnalysisService(AnalysisDesignSectionRepository sectionRepository,
                           AnalysisDesignDocumentRepository documentRepository,
                           SoftwareLookupService softwareLookupService, DocumentService documentService,
                           AuditService auditService, CurrentUserProvider currentUserProvider) {
        this.sectionRepository = sectionRepository;
        this.documentRepository = documentRepository;
        this.softwareLookupService = softwareLookupService;
        this.documentService = documentService;
        this.auditService = auditService;
        this.currentUserProvider = currentUserProvider;
    }

    @Transactional(readOnly = true)
    public AnalysisOverviewResponse getOverview(UUID softwareId) {
        softwareLookupService.requireActive(softwareId);
        Map<String, AnalysisDesignSection> sectionsByCategory = new LinkedHashMap<>();
        for (AnalysisDesignSection section : sectionRepository.findBySoftwareId(softwareId)) {
            sectionsByCategory.put(section.getCategory(), section);
        }
        List<AnalysisDesignDocument> links = documentRepository.findBySoftwareId(softwareId);
        List<AnalysisSectionResponse> sections = new ArrayList<>();
        for (Map.Entry<String, String> entry : CATEGORIES.entrySet()) {
            String category = entry.getKey();
            AnalysisDesignSection section = sectionsByCategory.get(category);
            List<UUID> documentIds = links.stream()
                    .filter(link -> Objects.equals(link.getCategory(), category))
                    .map(AnalysisDesignDocument::getDocumentId)
                    .toList();
            sections.add(new AnalysisSectionResponse(category, entry.getValue(),
                    section == null ? null : section.getContent(),
                    section == null ? null : section.getLastModifiedBy(),
                    section == null ? null : section.getLastModifiedDate(),
                    documentIds));
        }
        return new AnalysisOverviewResponse(softwareId, sections);
    }

    @Transactional
    public AnalysisSectionResponse updateSection(UUID softwareId, String rawCategory, AnalysisUpdateRequest request) {
        softwareLookupService.requireActive(softwareId);
        String category = normalizeCategory(rawCategory);
        AnalysisDesignSection section = sectionRepository.findBySoftwareIdAndCategory(softwareId, category)
                .orElseGet(() -> {
                    AnalysisDesignSection created = new AnalysisDesignSection();
                    created.setSoftwareId(softwareId);
                    created.setCategory(category);
                    created.setCreatedBy(currentUserProvider.username());
                    return created;
                });
        Map<String, Object> oldValues = section.getId() == null ? null : auditMap(section);
        section.setContent(request.content());
        section.setLastModifiedBy(currentUserProvider.username());
        AnalysisDesignSection saved = sectionRepository.save(section);
        auditService.record("AnalysisDesign", saved.getId(), oldValues == null ? "INSERT" : "UPDATE",
                oldValues, auditMap(saved));
        List<UUID> documentIds = documentRepository.findBySoftwareIdAndCategory(softwareId, category).stream()
                .map(AnalysisDesignDocument::getDocumentId).toList();
        return new AnalysisSectionResponse(category, CATEGORIES.get(category), saved.getContent(),
                saved.getLastModifiedBy(), saved.getLastModifiedDate(), documentIds);
    }

    @Transactional
    public AnalysisDocumentLinkResponse linkDocument(UUID softwareId, AnalysisDocumentLinkRequest request) {
        softwareLookupService.requireActive(softwareId);
        String category = normalizeCategory(request.category());
        if (!documentService.documentBelongsTo(request.documentId(), softwareId)) {
            throw new ResourceNotFoundException("SoftwareDocument for software " + softwareId,
                    request.documentId());
        }
        AnalysisDesignDocument link = new AnalysisDesignDocument();
        link.setSoftwareId(softwareId);
        link.setCategory(category);
        link.setDocumentId(request.documentId());
        link.setCreatedBy(currentUserProvider.username());
        link.setLastModifiedBy(currentUserProvider.username());
        AnalysisDesignDocument saved = documentRepository.save(link);
        auditService.record("AnalysisDesignDocument", saved.getId(), "INSERT", null, auditMap(saved));
        return new AnalysisDocumentLinkResponse(saved.getId(), saved.getSoftwareId(), saved.getCategory(),
                saved.getDocumentId(), saved.getCreatedDate());
    }

    private String normalizeCategory(String rawCategory) {
        if (rawCategory == null || rawCategory.isBlank()) {
            throw new BadRequestException("دسته‌بندی تحلیل و طراحی الزامی است");
        }
        String category = rawCategory.trim().toUpperCase(Locale.ROOT);
        if (!CATEGORIES.containsKey(category)) {
            throw new BadRequestException("دسته‌بندی تحلیل و طراحی نامعتبر است: " + rawCategory);
        }
        return category;
    }

    private Map<String, Object> auditMap(AnalysisDesignSection section) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("softwareId", section.getSoftwareId());
        map.put("category", section.getCategory());
        map.put("content", section.getContent());
        return map;
    }

    private Map<String, Object> auditMap(AnalysisDesignDocument link) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("softwareId", link.getSoftwareId());
        map.put("category", link.getCategory());
        map.put("documentId", link.getDocumentId());
        return map;
    }
}
