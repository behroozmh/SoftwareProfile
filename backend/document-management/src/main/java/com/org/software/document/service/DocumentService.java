package com.org.software.document.service;

import com.org.software.audit.service.AuditService;
import com.org.software.common.exception.ResourceNotFoundException;
import com.org.software.common.security.CurrentUserProvider;
import com.org.software.document.dto.DocumentDtos.DocumentResponse;
import com.org.software.document.dto.DocumentDtos.DocumentVersionResponse;
import com.org.software.document.dto.DocumentDtos.DownloadFile;
import com.org.software.document.entity.DocumentVersion;
import com.org.software.document.entity.SoftwareDocument;
import com.org.software.document.repository.DocumentVersionRepository;
import com.org.software.document.repository.SoftwareDocumentRepository;
import com.org.software.software.service.SoftwareLookupService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class DocumentService {

    private final SoftwareDocumentRepository documentRepository;
    private final DocumentVersionRepository documentVersionRepository;
    private final DocumentStorageService storageService;
    private final SoftwareLookupService softwareLookupService;
    private final AuditService auditService;
    private final CurrentUserProvider currentUserProvider;

    public DocumentService(SoftwareDocumentRepository documentRepository,
                           DocumentVersionRepository documentVersionRepository,
                           DocumentStorageService storageService, SoftwareLookupService softwareLookupService,
                           AuditService auditService, CurrentUserProvider currentUserProvider) {
        this.documentRepository = documentRepository;
        this.documentVersionRepository = documentVersionRepository;
        this.storageService = storageService;
        this.softwareLookupService = softwareLookupService;
        this.auditService = auditService;
        this.currentUserProvider = currentUserProvider;
    }

    @Transactional(readOnly = true)
    public List<DocumentResponse> list(UUID softwareId) {
        softwareLookupService.requireActive(softwareId);
        return documentRepository.findBySoftwareIdAndIsActiveTrueOrderByUploadDateDesc(softwareId).stream()
                .map(this::toResponse).toList();
    }

    @Transactional
    public DocumentResponse upload(UUID softwareId, String title, String documentType, MultipartFile file) {
        softwareLookupService.requireActive(softwareId);
        if (file == null || file.isEmpty()) {
            throw new com.org.software.common.exception.BadRequestException("فایل الزامی است");
        }
        String originalName = file.getOriginalFilename() == null ? "file" : file.getOriginalFilename();
        String extension = storageService.validateFile(originalName, file.getSize());
        String username = currentUserProvider.username();
        SoftwareDocument document = new SoftwareDocument();
        document.setSoftwareId(softwareId);
        document.setTitle(title);
        document.setDocumentType(documentType);
        document.setUploadedBy(username);
        document.setUploadDate(LocalDateTime.now());
        document.setIsActive(true);
        document.setCreatedBy(username);
        document.setLastModifiedBy(username);
        SoftwareDocument saved = documentRepository.save(document);
        DocumentVersion version = storageService.storeVersion(saved.getId(), originalName, extension, bytes(file));
        auditService.record("SoftwareDocument", saved.getId(), "INSERT", null, auditMap(saved));
        auditService.record("DocumentVersion", version.getId(), "INSERT", null, versionAuditMap(version));
        return toResponse(saved, version);
    }

    @Transactional
    public DocumentVersionResponse addVersion(UUID documentId, MultipartFile file) {
        SoftwareDocument document = requireActiveDocument(documentId);
        if (file == null || file.isEmpty()) {
            throw new com.org.software.common.exception.BadRequestException("فایل الزامی است");
        }
        String originalName = file.getOriginalFilename() == null ? "file" : file.getOriginalFilename();
        String extension = storageService.validateFile(originalName, file.getSize());
        DocumentVersion version = storageService.storeVersion(documentId, originalName, extension, bytes(file));
        document.setLastModifiedBy(currentUserProvider.username());
        documentRepository.save(document);
        auditService.record("DocumentVersion", version.getId(), "INSERT", null, versionAuditMap(version));
        return toVersionResponse(version);
    }

    @Transactional(readOnly = true)
    public List<DocumentVersionResponse> versions(UUID documentId) {
        requireActiveDocument(documentId);
        return documentVersionRepository.findByDocumentIdAndIsActiveTrueOrderByVersionNumberDesc(documentId)
                .stream().map(this::toVersionResponse).toList();
    }

    @Transactional(readOnly = true)
    public DownloadFile download(UUID documentId, Integer versionNumber) {
        requireActiveDocument(documentId);
        DocumentVersion version = (versionNumber == null
                ? documentVersionRepository.findFirstByDocumentIdAndIsActiveTrueOrderByVersionNumberDesc(documentId)
                : documentVersionRepository.findByDocumentIdAndVersionNumberAndIsActiveTrue(documentId, versionNumber))
                .orElseThrow(() -> new ResourceNotFoundException("DocumentVersion for document", documentId));
        return new DownloadFile(version.getFileData(), version.getFileName(), version.getFileType(),
                version.getFileSize());
    }

    @Transactional
    public DocumentResponse approve(UUID documentId) {
        SoftwareDocument document = requireActiveDocument(documentId);
        Map<String, Object> oldValues = auditMap(document);
        String username = currentUserProvider.username();
        document.setApprovedBy(username);
        document.setApprovedDate(LocalDateTime.now());
        document.setLastModifiedBy(username);
        SoftwareDocument saved = documentRepository.save(document);
        auditService.record("SoftwareDocument", saved.getId(), "UPDATE", oldValues, auditMap(saved));
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public boolean documentExists(UUID documentId) {
        return documentRepository.existsByIdAndIsActiveTrue(documentId);
    }

    @Transactional(readOnly = true)
    public boolean documentBelongsTo(UUID documentId, UUID softwareId) {
        return documentRepository.findByIdAndIsActiveTrue(documentId)
                .map(document -> java.util.Objects.equals(document.getSoftwareId(), softwareId))
                .orElse(false);
    }

    private SoftwareDocument requireActiveDocument(UUID id) {
        return documentRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("SoftwareDocument", id));
    }

    private byte[] bytes(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException ex) {
            throw new IllegalStateException("خطا در خواندن فایل بارگذاری‌شده", ex);
        }
    }

    private DocumentResponse toResponse(SoftwareDocument document) {
        DocumentVersion latest = documentVersionRepository
                .findFirstByDocumentIdAndIsActiveTrueOrderByVersionNumberDesc(document.getId()).orElse(null);
        return toResponse(document, latest);
    }

    private DocumentResponse toResponse(SoftwareDocument document, DocumentVersion latest) {
        return new DocumentResponse(document.getId(), document.getSoftwareId(), document.getTitle(),
                document.getDocumentType(), document.getUploadedBy(), document.getUploadDate(),
                document.getApprovedBy(), document.getApprovedDate(), document.getIsActive(),
                latest == null ? null : toVersionResponse(latest));
    }

    private DocumentVersionResponse toVersionResponse(DocumentVersion version) {
        return new DocumentVersionResponse(version.getId(), version.getDocumentId(), version.getFileName(),
                version.getFileType(), version.getFileSize(), version.getVersionNumber(), version.getUploadedBy(),
                version.getUploadedDate(), version.getIsActive());
    }

    private Map<String, Object> auditMap(SoftwareDocument document) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("softwareId", document.getSoftwareId());
        map.put("title", document.getTitle());
        map.put("documentType", document.getDocumentType());
        map.put("approvedBy", document.getApprovedBy());
        map.put("isActive", document.getIsActive());
        return map;
    }

    private Map<String, Object> versionAuditMap(DocumentVersion version) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("documentId", version.getDocumentId());
        map.put("fileName", version.getFileName());
        map.put("fileType", version.getFileType());
        map.put("fileSize", version.getFileSize());
        map.put("versionNumber", version.getVersionNumber());
        return map;
    }
}
