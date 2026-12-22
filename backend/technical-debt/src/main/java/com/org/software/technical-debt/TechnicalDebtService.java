package com.org.software.technicaldebt;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Service layer for TechnicalDebt management.
 */
@Service
public class TechnicalDebtService {

    @Autowired
    private TechnicalDebtRepository technicalDebtRepository;

    @Autowired
    private SoftwareService softwareService; // From software-management module

    public TechnicalDebt createTechnicalDebt(String title, String description,
                                             String debtType, String severity,
                                             Double estimatedEffort, Double technicalScore,
                                             String status, String softwareCode) {
        TechnicalDebt debt = new TechnicalDebt();
        debt.setTitle(title);
        debt.setDescription(description);
        debt.setDebtType(debtType);
        debt.setSeverity(severity);
        debt.setEstimatedEffort(estimatedEffort);
        debt.setTechnicalScore(technicalScore);
        debt.setStatus(status);
        debt.setDiscoveredDate(LocalDate.now());

        // Associate with software if code provided
        if (softwareCode != null && !softwareCode.isEmpty()) {
            // Look up software by code
        }

        return technicalDebtRepository.save(debt);
    }

    public TechnicalDebt updateTechnicalDebt(Long id, String title, String description,
                                             String debtType, String severity,
                                             Double estimatedEffort, Double technicalScore,
                                             String status) {
        Optional<TechnicalDebt> optional = technicalDebtRepository.findById(id);
        if (optional.isPresent()) {
            TechnicalDebt debt = optional.get();
            debt.setTitle(title);
            debt.setDescription(description);
            debt.setDebtType(debtType);
            debt.setSeverity(severity);
            debt.setEstimatedEffort(estimatedEffort);
            debt.setTechnicalScore(technicalScore);
            debt.setStatus(status);
            return technicalDebtRepository.save(debt);
        }
        return null;
    }

    public List<TechnicalDebt> getAllTechnicalDebt() {
        return technicalDebtRepository.findAll();
    }

    public List<TechnicalDebt> getTechnicalDebtByType(String debtType) {
        return technicalDebtRepository.findByDebtType(debtType);
    }

    public List<TechnicalDebt> getTechnicalDebtBySeverity(String severity) {
        return technicalDebtRepository.findBySeverity(severity);
    }

    public List<TechnicalDebt> getTechnicalDebtByStatus(String status) {
        return technicalDebtRepository.findByStatus(status);
    }

    public TechnicalDebt getTechnicalDebtById(Long id) {
        return technicalDebtRepository.findById(id).orElse(null);
    }

    public TechnicalDebt getTechnicalDebtByTitle(String title) {
        return technicalDebtRepository.findByTitle(title).orElse(null);
    }

    public void deleteTechnicalDebt(Long id) {
        technicalDebtRepository.deleteById(id);
    }
}