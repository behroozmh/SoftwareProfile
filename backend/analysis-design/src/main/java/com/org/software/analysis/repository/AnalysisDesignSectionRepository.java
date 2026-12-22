package com.org.software.analysis.repository;

import com.org.software.analysis.entity.AnalysisDesignSection;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AnalysisDesignSectionRepository extends JpaRepository<AnalysisDesignSection, UUID> {

    List<AnalysisDesignSection> findBySoftwareId(UUID softwareId);

    Optional<AnalysisDesignSection> findBySoftwareIdAndCategory(UUID softwareId, String category);
}
