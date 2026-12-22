package com.org.software.software.service;

import com.org.software.audit.service.AuditService;
import com.org.software.common.exception.BadRequestException;
import com.org.software.common.exception.ConflictException;
import com.org.software.common.exception.ResourceNotFoundException;
import com.org.software.common.security.CurrentUserProvider;
import com.org.software.software.dto.SoftwareDtos.SoftwareRequest;
import com.org.software.software.dto.SoftwareDtos.SoftwareResponse;
import com.org.software.software.dto.SoftwareDtos.SoftwareVersionRequest;
import com.org.software.software.dto.SoftwareDtos.SoftwareVersionResponse;
import com.org.software.software.entity.Software;
import com.org.software.software.entity.SoftwareVersion;
import com.org.software.software.repository.SoftwareRepository;
import com.org.software.software.repository.SoftwareVersionRepository;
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
public class SoftwareService {

    private final SoftwareRepository softwareRepository;
    private final SoftwareVersionRepository softwareVersionRepository;
    private final CodeGenerator codeGenerator;
    private final AuditService auditService;
    private final CurrentUserProvider currentUserProvider;

    public SoftwareService(SoftwareRepository softwareRepository, SoftwareVersionRepository softwareVersionRepository,
                           CodeGenerator codeGenerator, AuditService auditService,
                           CurrentUserProvider currentUserProvider) {
        this.softwareRepository = softwareRepository;
        this.softwareVersionRepository = softwareVersionRepository;
        this.codeGenerator = codeGenerator;
        this.auditService = auditService;
        this.currentUserProvider = currentUserProvider;
    }

    @Transactional
    public SoftwareResponse create(SoftwareRequest request) {
        validateLifecycle(request.lifecycleStatus());
        Software software = new Software();
        apply(software, request);
        software.setCode(codeGenerator.nextSoftwareCode());
        software.setIsActive(true);
        software.setVersion(1);
        software.setCreatedBy(currentUserProvider.username());
        software.setLastModifiedBy(currentUserProvider.username());
        if (software.getLifecycleStatus() == null || software.getLifecycleStatus().isBlank()) {
            software.setLifecycleStatus("پیشنهادی");
        }
        Software saved = softwareRepository.save(software);
        auditService.record("Software", saved.getId(), "INSERT", null, auditMap(saved));
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public Page<SoftwareResponse> list(String name, String ownerUnit, String lifecycleStatus, int page, int size) {
        Specification<Software> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.isTrue(root.get("isActive")));
            if (name != null && !name.isBlank()) {
                String pattern = "%" + name.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("nameFa")), pattern),
                        cb.like(cb.lower(root.get("nameEn")), pattern),
                        cb.like(cb.lower(root.get("code")), pattern)
                ));
            }
            if (ownerUnit != null && !ownerUnit.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("ownerUnit")), "%" + ownerUnit.trim().toLowerCase() + "%"));
            }
            if (lifecycleStatus != null && !lifecycleStatus.isBlank()) {
                predicates.add(cb.equal(root.get("lifecycleStatus"), lifecycleStatus));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdDate"));
        return softwareRepository.findAll(spec, pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public SoftwareResponse get(UUID id) {
        return toResponse(requireActive(id));
    }

    @Transactional
    public SoftwareResponse update(UUID id, SoftwareRequest request) {
        validateLifecycle(request.lifecycleStatus());
        Software software = requireActive(id);
        Map<String, Object> oldValues = auditMap(software);
        apply(software, request);
        if (software.getLifecycleStatus() == null || software.getLifecycleStatus().isBlank()) {
            software.setLifecycleStatus("پیشنهادی");
        }
        software.setLastModifiedBy(currentUserProvider.username());
        Software saved = softwareRepository.saveAndFlush(software);
        auditService.record("Software", saved.getId(), "UPDATE", oldValues, auditMap(saved));
        return toResponse(saved);
    }

    @Transactional
    public void softDelete(UUID id) {
        Software software = requireActive(id);
        Map<String, Object> oldValues = auditMap(software);
        software.setIsActive(false);
        software.setLastModifiedBy(currentUserProvider.username());
        Software saved = softwareRepository.save(software);
        auditService.record("Software", saved.getId(), "DELETE", oldValues, auditMap(saved));
    }

    @Transactional(readOnly = true)
    public List<SoftwareVersionResponse> versions(UUID softwareId) {
        requireActive(softwareId);
        return softwareVersionRepository.findBySoftwareIdAndIsActiveTrueOrderByCreatedDateDesc(softwareId)
                .stream().map(this::toVersionResponse).toList();
    }

    @Transactional
    public SoftwareVersionResponse addVersion(UUID softwareId, SoftwareVersionRequest request) {
        Software software = requireActive(softwareId);
        if (request.lifecycleStatus() != null && !request.lifecycleStatus().isBlank()) {
            validateLifecycle(request.lifecycleStatus());
        }
        if (softwareVersionRepository.existsBySoftwareIdAndVersionNumberAndIsActiveTrue(softwareId, request.versionNumber())) {
            throw new ConflictException("نسخه " + request.versionNumber() + " قبلاً برای این نرم‌افزار ثبت شده است");
        }
        SoftwareVersion version = new SoftwareVersion();
        version.setSoftwareId(softwareId);
        version.setVersionNumber(request.versionNumber());
        version.setReleaseDate(request.releaseDate());
        version.setChangesSummary(request.changesSummary());
        version.setLifecycleStatus(request.lifecycleStatus());
        version.setIsActive(true);
        version.setCreatedBy(currentUserProvider.username());
        version.setLastModifiedBy(currentUserProvider.username());
        SoftwareVersion saved = softwareVersionRepository.save(version);
        Map<String, Object> audit = new LinkedHashMap<>();
        audit.put("softwareId", softwareId);
        audit.put("softwareCode", software.getCode());
        audit.put("versionNumber", saved.getVersionNumber());
        auditService.record("SoftwareVersion", saved.getId(), "INSERT", null, audit);
        return toVersionResponse(saved);
    }

    private Software requireActive(UUID id) {
        return softwareRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Software", id));
    }

    private void apply(Software software, SoftwareRequest request) {
        software.setNameFa(request.nameFa());
        software.setNameEn(request.nameEn());
        software.setDescription(request.description());
        software.setOwnerUnit(request.ownerUnit());
        software.setProductOwner(request.productOwner());
        software.setProjectManager(request.projectManager());
        software.setTechnicalManager(request.technicalManager());
        software.setProductionTeam(request.productionTeam());
        software.setStartDate(request.startDate());
        software.setGoLiveDate(request.goLiveDate());
        if (request.lifecycleStatus() != null && !request.lifecycleStatus().isBlank()) {
            software.setLifecycleStatus(request.lifecycleStatus());
        }
        software.setImportanceLevel(request.importanceLevel());
        software.setSensitivityLevel(request.sensitivityLevel());
        software.setBusinessGroup(request.businessGroup());
    }

    private void validateLifecycle(String status) {
        if (status != null && !status.isBlank() && !LifecycleStatuses.ALLOWED.contains(status)) {
            throw new BadRequestException("وضعیت چرخه عمر نامعتبر است: " + status);
        }
    }

    private SoftwareResponse toResponse(Software s) {
        return new SoftwareResponse(
                s.getId(), s.getCode(), s.getNameFa(), s.getNameEn(), s.getDescription(),
                s.getOwnerUnit(), s.getProductOwner(), s.getProjectManager(), s.getTechnicalManager(),
                s.getProductionTeam(), s.getStartDate(), s.getGoLiveDate(), s.getLifecycleStatus(),
                s.getImportanceLevel(), s.getSensitivityLevel(), s.getBusinessGroup(), s.getIsActive(),
                s.getVersion(), s.getCreatedBy(), s.getCreatedDate(), s.getLastModifiedBy(), s.getLastModifiedDate()
        );
    }

    private SoftwareVersionResponse toVersionResponse(SoftwareVersion v) {
        return new SoftwareVersionResponse(v.getId(), v.getSoftwareId(), v.getVersionNumber(), v.getReleaseDate(),
                v.getChangesSummary(), v.getLifecycleStatus(), v.getIsActive(), v.getCreatedBy(), v.getCreatedDate());
    }

    private Map<String, Object> auditMap(Software s) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", s.getId());
        map.put("code", s.getCode());
        map.put("nameFa", s.getNameFa());
        map.put("nameEn", s.getNameEn());
        map.put("ownerUnit", s.getOwnerUnit());
        map.put("lifecycleStatus", s.getLifecycleStatus());
        map.put("isActive", s.getIsActive());
        map.put("version", s.getVersion());
        return map;
    }
}
