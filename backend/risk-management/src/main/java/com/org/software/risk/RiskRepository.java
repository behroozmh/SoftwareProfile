package com.org.software.risk;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for Risk entities.
 */
@Repository
public interface RiskRepository extends JpaRepository<Risk, Long> {

    List<Risk> findByCategory(String category);

    List<Risk> findByStatus(String status);

    List<Risk> findByRiskScoreGreaterThanEqual(Double score);

    @Query("select r from Risk r where r.software.code = ?1")
    List<Risk> findBySoftwareCode(String softwareCode);

    Optional<Risk> findByTitle(String title);
}