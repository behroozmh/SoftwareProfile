package com.org.software.technicaldebt;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for TechnicalDebt entities.
 */
@Repository
public interface TechnicalDebtRepository extends JpaRepository<TechnicalDebt, Long> {

    List<TechnicalDebt> findByDebtType(String debtType);

    List<TechnicalDebt> findBySeverity(String severity);

    List<TechnicalDebt> findByStatus(String status);

    List<TechnicalDebt> findBySoftwareCode(String softwareCode);

    TechnicalDebt findByTitle(String title);
}