package com.org.software.document.repository;

import com.org.software.document.entity.SoftwareDocument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SoftwareDocumentRepository extends JpaRepository<SoftwareDocument, UUID> {

    Optional<SoftwareDocument> findByIdAndIsActiveTrue(UUID id);

    List<SoftwareDocument> findBySoftwareIdAndIsActiveTrueOrderByUploadDateDesc(UUID softwareId);

    boolean existsByIdAndIsActiveTrue(UUID id);
}
