package com.org.software.risk;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service layer for Risk management.
 */
@Service
public class RiskService {

    @Autowired
    private RiskRepository riskRepository;

    @Autowired
    private SoftwareService softwareService; // Assuming this exists in software-management

    public Risk createRisk(String title, String description, Double riskScore,
                           String category, String status, String softwareCode) {
        Risk risk = new Risk();
        risk.setTitle(title);
        risk.setDescription(description);
        risk.setRiskScore(riskScore);
        risk.setCategory(category);
        risk.setStatus(status);
        risk.setDetectedDate(LocalDate.now());

        // Associate with software if code provided
        if (softwareCode != null && !softwareCode.isEmpty()) {
            // Look up software by code - this would need the softwareService
            // For now, we'll set it null and let the caller associate it later
        }

        return riskRepository.save(risk);
    }

    public Risk updateRisk(Long id, String title, String description, Double riskScore,
                           String category, String status) {
        Optional<Risk> optional = riskRepository.findById(id);
        if (optional.isPresent()) {
            Risk risk = optional.get();
            risk.setTitle(title);
            risk.setDescription(description);
            risk.setRiskScore(riskScore);
            risk.setCategory(category);
            risk.setStatus(status);
            return riskRepository.save(risk);
        }
        return null;
    }

    public List<Risk> getAllRisks() {
        return riskRepository.findAll();
    }

    public List<Risk> getRisksByCategory(String category) {
        return riskRepository.findByCategory(category);
    }

    public List<Risk> getRisksByStatus(String status) {
        return riskRepository.findByStatus(status);
    }

    public List<Risk> getRisksByScoreGreaterThan(Double score) {
        return riskRepository.findByRiskScoreGreaterThanEqual(score);
    }

    public List<Risk> getRisksBySoftwareCode(String softwareCode) {
        return riskRepository.findBySoftwareCode(softwareCode);
    }

    public Risk getRiskById(Long id) {
        return riskRepository.findById(id).orElse(null);
    }

    public Risk getRiskByTitle(String title) {
        return riskRepository.findByTitle(title).orElse(null);
    }

    public void deleteRisk(Long id) {
        riskRepository.deleteById(id);
    }
}