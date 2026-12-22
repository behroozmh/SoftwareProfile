package com.org.software.checklist.controller;

import com.org.software.checklist.dto.ChecklistDtos.EvidenceResponse;
import com.org.software.checklist.dto.ChecklistDtos.InstanceRequest;
import com.org.software.checklist.dto.ChecklistDtos.InstanceResponse;
import com.org.software.checklist.dto.ChecklistDtos.ResponseRequest;
import com.org.software.checklist.dto.ChecklistDtos.ResponseResponse;
import com.org.software.checklist.dto.ChecklistDtos.ScoreResponse;
import com.org.software.checklist.service.ChecklistService;
import com.org.software.common.api.ApiResponse;
import com.org.software.document.dto.DocumentDtos.DownloadFile;
import com.org.software.document.service.DocumentStorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/checklist")
@Tag(name = "Checklist Responses", description = "نمونه چک‌لیست، پاسخ، شاهد و محاسبه امتیاز")
public class ChecklistController {

    private final ChecklistService checklistService;
    private final DocumentStorageService documentStorageService;

    public ChecklistController(ChecklistService checklistService, DocumentStorageService documentStorageService) {
        this.checklistService = checklistService;
        this.documentStorageService = documentStorageService;
    }

    @GetMapping("/instances")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "نمونه‌های چک‌لیست یک نرم‌افزار")
    public ApiResponse<List<InstanceResponse>> instances(@RequestParam UUID softwareId) {
        return ApiResponse.ok(checklistService.listInstances(softwareId));
    }

    @PostMapping("/instances")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','ANALYST','SOFTWARE_OWNER','QA_MANAGER')")
    @Operation(summary = "ایجاد نمونه چک‌لیست برای نرم‌افزار")
    public ApiResponse<InstanceResponse> createInstance(@Valid @RequestBody InstanceRequest request) {
        return ApiResponse.created(checklistService.createInstance(request));
    }

    @GetMapping("/instances/{id}/responses")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "پاسخ‌های یک نمونه چک‌لیست")
    public ApiResponse<List<ResponseResponse>> responses(@PathVariable UUID id) {
        return ApiResponse.ok(checklistService.listResponses(id));
    }

    @PostMapping("/instances/{id}/responses")
    @PreAuthorize("hasAnyRole('ADMIN','ANALYST','SOFTWARE_OWNER','ARCHITECT','SECURITY_EXPERT','QA_MANAGER')")
    @Operation(summary = "ثبت یا به‌روزرسانی پاسخ سؤال")
    public ApiResponse<ResponseResponse> upsertResponse(@PathVariable UUID id,
                                                        @Valid @RequestBody ResponseRequest request) {
        return ApiResponse.ok(checklistService.upsertResponse(id, request));
    }

    @PostMapping(value = "/responses/{id}/evidence", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','ANALYST','SOFTWARE_OWNER','ARCHITECT','SECURITY_EXPERT','QA_MANAGER')")
    @Operation(summary = "بارگذاری فایل شاهد برای پاسخ")
    public ApiResponse<EvidenceResponse> uploadEvidence(@PathVariable UUID id,
                                                        @RequestParam("file") MultipartFile file,
                                                        @RequestParam(required = false) String description) {
        return ApiResponse.created(checklistService.uploadEvidence(id, file, description));
    }

    @GetMapping("/evidence/{id}/download")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "دانلود فایل شاهد از دیتابیس")
    public ResponseEntity<byte[]> downloadEvidence(@PathVariable UUID id) {
        DownloadFile file = checklistService.getEvidenceFile(id);
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(file.fileName(), StandardCharsets.UTF_8).build();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .contentType(MediaType.parseMediaType(documentStorageService.mimeType(file.fileType())))
                .contentLength(file.data().length)
                .body(file.data());
    }

    @GetMapping("/instances/{id}/score")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "محاسبه و دریافت امتیاز نمونه چک‌لیست")
    public ApiResponse<ScoreResponse> score(@PathVariable UUID id) {
        return ApiResponse.ok(checklistService.getScore(id));
    }
}
