package com.org.software.software.repository;

import com.org.software.software.entity.Software;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SoftwareRepository extends JpaRepository<Software, UUID>, JpaSpecificationExecutor<Software> {

    List<Software> findByIsActiveTrue();

    Optional<Software> findByIdAndIsActiveTrue(UUID id);

    Optional<Software> findByCode(String code);

    boolean existsByCode(String code);

    boolean existsByIdAndIsActiveTrue(UUID id);

    @Query("select s from Software s where s.isActive = true and s.importanceLevel = ?1")
    List<Software> findByImportanceLevel(String importanceLevel);

    @Query("select s from Software s where s.isActive = true and s.sensitivityLevel = ?1")
    List<Software> findBySensitivityLevel(String sensitivityLevel);

    @Query("select s from Software s where s.isActive = true order by s.createdDate desc")
    List<Software> findActiveSortedByDateDesc();

    @Query("select count(s) from Software s where s.isActive = true")
    Long countActiveSoftware();
}
