package com.org.software.document.service;

import com.org.software.common.exception.BadRequestException;
import com.org.software.common.exception.ResourceNotFoundException;
import com.org.software.common.security.CurrentUserProvider;
import com.org.software.document.entity.DocumentVersion;
import com.org.software.document.repository.DocumentVersionRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class DocumentStorageService {

    private static final Map<String, String> MIME_TYPES = Map.ofEntries(
            Map.entry("pdf", "application/pdf"),
            Map.entry("doc", "application/msword"),
            Map.entry("docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document"),
            Map.entry("xls", "application/vnd.ms-excel"),
            Map.entry("xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"),
            Map.entry("png", "image/png"),
            Map.entry("jpg", "image/jpeg"),
            Map.entry("jpeg", "image/jpeg"),
            Map.entry("vsd", "application/vnd.visio"),
            Map.entry("vsdx", "application/vnd.ms-visio.drawing")
    );

    private final DocumentVersionRepository documentVersionRepository;
    private final CurrentUserProvider currentUserProvider;
    private final Set<String> allowedTypes;
    private final long maxSizeBytes;

    public DocumentStorageService(DocumentVersionRepository documentVersionRepository,
                                  CurrentUserProvider currentUserProvider,
                                  @Value("${app.file.storage.allowed-types:pdf,doc,docx,xls,xlsx,png,jpg,jpeg,vsd,vsdx}")
                                  String allowedTypes,
                                  @Value("${app.file.storage.max-size-bytes:104857600}") long maxSizeBytes) {
        this.documentVersionRepository = documentVersionRepository;
        this.currentUserProvider = currentUserProvider;
        this.allowedTypes = Arrays.stream(allowedTypes.split(","))
                .map(String::trim).map(s -> s.toLowerCase(Locale.ROOT))
                .filter(s -> !s.isEmpty()).collect(Collectors.toSet());
        this.maxSizeBytes = maxSizeBytes;
    }

    public String validateFile(String fileName, long size) {
        if (fileName == null || fileName.isBlank()) {
            throw new BadRequestException("نام فایل الزامی است");
        }
        if (size <= 0) {
            throw new BadRequestException("فایل نمی‌تواند خالی باشد");
        }
        if (size > maxSizeBytes) {
            throw new BadRequestException("حجم فایل از حد مجاز ۱۰۰ مگابایت بیشتر است");
        }
        String extension = extensionOf(fileName);
        if (extension.isEmpty() || !allowedTypes.contains(extension)) {
            throw new BadRequestException("نوع فایل مجاز نیست. انواع مجاز: " + String.join(", ", allowedTypes));
        }
        return extension;
    }

    public String mimeType(String extension) {
        if (extension == null) {
            return "application/octet-stream";
        }
        return MIME_TYPES.getOrDefault(extension.toLowerCase(Locale.ROOT), "application/octet-stream");
    }

    public String extensionOf(String fileName) {
        int dot = fileName.lastIndexOf('.');
        if (dot < 0 || dot == fileName.length() - 1) {
            return "";
        }
        return fileName.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    @Transactional
    public DocumentVersion storeVersion(UUID documentId, String fileName, String extension, byte[] data) {
        String uploadedBy = currentUserProvider.username();
        int nextVersion = 1;
        if (documentId != null) {
            nextVersion = documentVersionRepository
                    .findFirstByDocumentIdAndIsActiveTrueOrderByVersionNumberDesc(documentId)
                    .map(v -> v.getVersionNumber() + 1)
                    .orElse(1);
        }
        DocumentVersion version = new DocumentVersion();
        version.setDocumentId(documentId);
        version.setFileName(fileName);
        version.setFileType(extension);
        version.setFileSize((long) data.length);
        version.setFileData(data);
        version.setVersionNumber(nextVersion);
        version.setUploadedBy(uploadedBy);
        version.setUploadedDate(LocalDateTime.now());
        version.setIsActive(true);
        version.setCreatedBy(uploadedBy);
        version.setLastModifiedBy(uploadedBy);
        return documentVersionRepository.save(version);
    }

    @Transactional
    public DocumentVersion storeStandaloneFile(String fileName, String extension, byte[] data) {
        return storeVersion(null, fileName, extension, data);
    }

    @Transactional(readOnly = true)
    public DocumentVersion requireVersion(UUID id) {
        return documentVersionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("DocumentVersion", id));
    }
}
