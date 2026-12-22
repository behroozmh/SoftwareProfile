package com.org.software.document.controller;

import com.org.software.common.api.ApiResponse;
import com.org.software.document.dto.DocumentDtos.DocumentResponse;
import com.org.software.document.dto.DocumentDtos.DocumentVersionResponse;
import com.org.software.document.dto.DocumentDtos.DownloadFile;
import com.org.software.document.service.DocumentService;
import com.org.software.document.service.DocumentStorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/documents")
@Tag(name = "Document Management", description = "مستندات نرم‌افزار، نسخه‌بندی و ذخیره فایل در دیتابیس")
public class DocumentController {

    private final DocumentService documentService;
    private final DocumentStorageService documentStorageService;

    public DocumentController(DocumentService documentService, DocumentStorageService documentStorageService) {
        this.documentService = documentService;
        this.documentStorageService = documentStorageService;
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "فهرست مستندات یک نرم‌افزار")
    public ApiResponse<List<DocumentResponse>> list(@RequestParam UUID softwareId) {
        return ApiResponse.ok(documentService.list(softwareId));
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','SOFTWARE_OWNER','ANALYST','ARCHITECT','SECURITY_EXPERT')")
    @Operation(summary = "بارگذاری فایل مستند و ذخیره در دیتابیس")
    public ApiResponse<DocumentResponse> upload(@RequestParam UUID softwareId,
                                                @RequestParam String title,
                                                @RequestParam(required = false) String documentType,
                                                @RequestParam("file") MultipartFile file) {
        return ApiResponse.created(documentService.upload(softwareId, title, documentType, file));
    }

    @PostMapping(value = "/{id}/versions", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','SOFTWARE_OWNER','ANALYST','ARCHITECT','SECURITY_EXPERT')")
    @Operation(summary = "بارگذاری نسخه جدید یک مستند")
    public ApiResponse<DocumentVersionResponse> addVersion(@PathVariable UUID id,
                                                           @RequestParam("file") MultipartFile file) {
        return ApiResponse.created(documentService.addVersion(id, file));
    }

    @GetMapping("/{id}/download")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "دانلود نسخه فایل از دیتابیس")
    public ResponseEntity<byte[]> download(@PathVariable UUID id,
                                           @RequestParam(required = false) Integer version) {
        DownloadFile file = documentService.download(id, version);
        String mime = documentStorageService.mimeType(file.fileType());
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(file.fileName(), StandardCharsets.UTF_8).build();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .contentType(MediaType.parseMediaType(mime))
                .contentLength(file.data().length)
                .body(file.data());
    }

    @GetMapping("/{id}/versions")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "تاریخچه نسخه‌های یک مستند")
    public ApiResponse<List<DocumentVersionResponse>> versions(@PathVariable UUID id) {
        return ApiResponse.ok(documentService.versions(id));
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN','SOFTWARE_OWNER','ARCHITECT','QA_MANAGER')")
    @Operation(summary = "تأیید مستند توسط مسئول")
    public ApiResponse<DocumentResponse> approve(@PathVariable UUID id) {
        return ApiResponse.ok(documentService.approve(id));
    }
}
