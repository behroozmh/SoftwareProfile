package com.org.software.analysis.repository;

import com.org.software.analysis.entity.AnalysisDesignDocument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AnalysisDesignDocumentRepository extends JpaRepository<AnalysisDesignDocument, UUID> {

    List<AnalysisDesignDocument> findBySoftwareId(UUID softwareId);

    List<AnalysisDesignDocument> findBySoftwareIdAndCategory(UUID softwareId, String category);
}
