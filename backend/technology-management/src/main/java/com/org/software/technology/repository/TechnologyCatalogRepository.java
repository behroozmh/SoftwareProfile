package com.org.software.technology.repository;

import com.org.software.technology.entity.TechnologyCatalog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

public interface TechnologyCatalogRepository extends JpaRepository<TechnologyCatalog, UUID>,
        JpaSpecificationExecutor<TechnologyCatalog> {

    Optional<TechnologyCatalog> findByIdAndIsActiveTrue(UUID id);

    boolean existsByNameIgnoreCaseAndCategoryIgnoreCaseAndIsActiveTrue(String name, String category);
}
