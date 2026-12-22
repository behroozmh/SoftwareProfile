package com.org.software.document.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public final class DocumentDtos {

    private DocumentDtos() {
    }

    public record DocumentResponse(
            UUID id,
            UUID softwareId,
            String title,
            String documentType,
            String uploadedBy,
            LocalDateTime uploadDate,
            String approvedBy,
            LocalDateTime approvedDate,
            Boolean isActive,
            DocumentVersionResponse latestVersion
    ) {
    }

    public record DocumentVersionResponse(
            UUID id,
            UUID documentId,
            String fileName,
            String fileType,
            Long fileSize,
            Integer versionNumber,
            String uploadedBy,
            LocalDateTime uploadedDate,
            Boolean isActive
    ) {
    }

    public record DownloadFile(
            byte[] data,
            String fileName,
            String fileType,
            Long fileSize
    ) {
    }
}
