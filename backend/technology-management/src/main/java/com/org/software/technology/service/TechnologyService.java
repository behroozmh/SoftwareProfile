package com.org.software.technology.service;

import com.org.software.audit.service.AuditService;
import com.org.software.common.exception.ConflictException;
import com.org.software.common.exception.ResourceNotFoundException;
import com.org.software.common.security.CurrentUserProvider;
import com.org.software.software.service.SoftwareLookupService;
import com.org.software.technology.dto.TechnologyDtos.AssignTechnologyRequest;
import com.org.software.technology.dto.TechnologyDtos.SoftwareTechnologyResponse;
import com.org.software.technology.dto.TechnologyDtos.TechnologyRequest;
import com.org.software.technology.dto.TechnologyDtos.TechnologyResponse;
import com.org.software.technology.entity.SoftwareTechnology;
import com.org.software.technology.entity.TechnologyCatalog;
import com.org.software.technology.repository.SoftwareTechnologyRepository;
import com.org.software.technology.repository.TechnologyCatalogRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class TechnologyService {

    private final TechnologyCatalogRepository catalogRepository;
    private final SoftwareTechnologyRepository softwareTechnologyRepository;
    private final SoftwareLookupService softwareLookupService;
    private final AuditService auditService;
    private final CurrentUserProvider currentUserProvider;

    public TechnologyService(TechnologyCatalogRepository catalogRepository,
                             SoftwareTechnologyRepository softwareTechnologyRepository,
                             SoftwareLookupService softwareLookupService, AuditService auditService,
                             CurrentUserProvider currentUserProvider) {
        this.catalogRepository = catalogRepository;
        this.softwareTechnologyRepository = softwareTechnologyRepository;
        this.softwareLookupService = softwareLookupService;
        this.auditService = auditService;
        this.currentUserProvider = currentUserProvider;
    }

    @Transactional(readOnly = true)
    public Page<TechnologyResponse> listCatalog(String category, String name, int page, int size) {
        Specification<TechnologyCatalog> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.isTrue(root.get("isActive")));
            if (category != null && !category.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("category")), category.trim().toLowerCase()));
            }
            if (name != null && !name.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("name")), "%" + name.trim().toLowerCase() + "%"));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "name"));
        return catalogRepository.findAll(spec, pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public TechnologyResponse get(UUID id) {
        return toResponse(requireActive(id));
    }

    @Transactional
    public TechnologyResponse create(TechnologyRequest request) {
        if (catalogRepository.existsByNameIgnoreCaseAndCategoryIgnoreCaseAndIsActiveTrue(
                request.name(), request.category())) {
            throw new ConflictException("این فناوری در کاتالوگ وجود دارد");
        }
        TechnologyCatalog technology = new TechnologyCatalog();
        apply(technology, request);
        technology.setIsActive(true);
        technology.setCreatedBy(currentUserProvider.username());
        technology.setLastModifiedBy(currentUserProvider.username());
        TechnologyCatalog saved = catalogRepository.save(technology);
        auditService.record("TechnologyCatalog", saved.getId(), "INSERT", null, auditMap(saved));
        return toResponse(saved);
    }

    @Transactional
    public TechnologyResponse update(UUID id, TechnologyRequest request) {
        TechnologyCatalog technology = requireActive(id);
        Map<String, Object> oldValues = auditMap(technology);
        apply(technology, request);
        technology.setLastModifiedBy(currentUserProvider.username());
        TechnologyCatalog saved = catalogRepository.save(technology);
        auditService.record("TechnologyCatalog", saved.getId(), "UPDATE", oldValues, auditMap(saved));
        return toResponse(saved);
    }

    @Transactional
    public void softDelete(UUID id) {
        TechnologyCatalog technology = requireActive(id);
        Map<String, Object> oldValues = auditMap(technology);
        technology.setIsActive(false);
        technology.setLastModifiedBy(currentUserProvider.username());
        TechnologyCatalog saved = catalogRepository.save(technology);
        auditService.record("TechnologyCatalog", saved.getId(), "DELETE", oldValues, auditMap(saved));
    }

    @Transactional(readOnly = true)
    public List<SoftwareTechnologyResponse> listSoftwareTechnologies(UUID softwareId) {
        softwareLookupService.requireActive(softwareId);
        return softwareTechnologyRepository.findBySoftwareIdAndIsActiveTrueOrderByCreatedDateDesc(softwareId)
                .stream().map(this::toSoftwareTechnologyResponse).toList();
    }

    @Transactional
    public SoftwareTechnologyResponse assign(UUID softwareId, AssignTechnologyRequest request) {
        softwareLookupService.requireActive(softwareId);
        TechnologyCatalog technology = requireActive(request.technologyId());
        SoftwareTechnology entity = softwareTechnologyRepository
                .findBySoftwareIdAndTechnologyIdAndIsActiveTrue(softwareId, technology.getId())
                .orElseGet(() -> {
                    SoftwareTechnology created = new SoftwareTechnology();
                    created.setSoftwareId(softwareId);
                    created.setTechnologyId(technology.getId());
                    created.setIsActive(true);
                    created.setCreatedBy(currentUserProvider.username());
                    return created;
                });
        Map<String, Object> oldValues = entity.getId() == null ? null : auditMap(entity, technology.getName());
        entity.setVersionUsed(request.versionUsed());
        entity.setUsageDescription(request.usageDescription());
        entity.setTargetUpgradeVersion(request.targetUpgradeVersion());
        entity.setLastModifiedBy(currentUserProvider.username());
        SoftwareTechnology saved = softwareTechnologyRepository.save(entity);
        auditService.record("SoftwareTechnology", saved.getId(), oldValues == null ? "INSERT" : "UPDATE",
                oldValues, auditMap(saved, technology.getName()));
        return toSoftwareTechnologyResponse(saved);
    }

    private TechnologyCatalog requireActive(UUID id) {
        return catalogRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("TechnologyCatalog", id));
    }

    private void apply(TechnologyCatalog technology, TechnologyRequest request) {
        technology.setName(request.name());
        technology.setCategory(request.category());
        technology.setRecommendedVersion(request.recommendedVersion());
        technology.setSupportStatus(request.supportStatus());
        technology.setEndOfSupportDate(request.endOfSupportDate());
    }

    private TechnologyResponse toResponse(TechnologyCatalog t) {
        return new TechnologyResponse(t.getId(), t.getName(), t.getCategory(), t.getRecommendedVersion(),
                t.getSupportStatus(), t.getEndOfSupportDate(), t.getIsActive(), t.getCreatedDate());
    }

    private SoftwareTechnologyResponse toSoftwareTechnologyResponse(SoftwareTechnology st) {
        String techName = catalogRepository.findById(st.getTechnologyId())
                .map(TechnologyCatalog::getName).orElse(null);
        return new SoftwareTechnologyResponse(st.getId(), st.getSoftwareId(), st.getTechnologyId(), techName,
                st.getVersionUsed(), st.getUsageDescription(), st.getTargetUpgradeVersion(), st.getCreatedDate());
    }

    private Map<String, Object> auditMap(TechnologyCatalog t) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("name", t.getName());
        map.put("category", t.getCategory());
        map.put("recommendedVersion", t.getRecommendedVersion());
        map.put("supportStatus", t.getSupportStatus());
        map.put("isActive", t.getIsActive());
        return map;
    }

    private Map<String, Object> auditMap(SoftwareTechnology st, String technologyName) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("softwareId", st.getSoftwareId());
        map.put("technologyId", st.getTechnologyId());
        map.put("technologyName", technologyName);
        map.put("versionUsed", st.getVersionUsed());
        map.put("targetUpgradeVersion", st.getTargetUpgradeVersion());
        return map;
    }
}
