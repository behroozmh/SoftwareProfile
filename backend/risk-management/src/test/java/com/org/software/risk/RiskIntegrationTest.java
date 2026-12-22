package com.org.software.risk;

import com.org.software.risk.entity.Risk;
import com.org.software.risk.repository.RiskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.jdbc.Sql;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class RiskIntegrationTest {

    @Autowired
    private RiskRepository riskRepository;

    @BeforeEach
    void setUp() {
        riskRepository.deleteAll();
    }

    @Test
    @Sql(scripts = "classpath:schema.sql")
    void testCreateAndRetrieveRisk() {
        Risk risk = new Risk();
        risk.setTitle("Test Risk");
        risk.setDescription("Test risk description");
        risk.setRiskScore(0.75);
        risk.setCategory("technical");
        risk.setStatus("OPEN");
        risk.setDetectedDate(LocalDate.now());

        Risk saved = riskRepository.save(risk);
        assertNotNull(saved.getId());
        assertEquals("Test Risk", saved.getTitle());

        // Retrieve and verify
        Optional<Risk> found = riskRepository.findById(saved.getId());
        assertTrue(found.isPresent());
        assertEquals("Test Risk", found.get().getTitle());
        assertEquals(0.75, found.get().getRiskScore());
    }

    @Test
    void testFindRisksByCategory() {
        // Create risks with different categories
        Risk risk1 = new Risk();
        risk1.setTitle("Technical Risk 1");
        risk1.setRiskScore(0.8);
        risk1.setCategory("technical");
        risk1.setStatus("OPEN");
        risk1.setDetectedDate(LocalDate.now());
        riskRepository.save(risk1);

        Risk risk2 = new Risk();
        risk2.setTitle("Security Risk");
        risk2.setRiskScore(0.9);
        risk2.setCategory("security");
        risk2.setStatus("OPEN");
        risk2.setDetectedDate(LocalDate.now());
        riskRepository.save(risk2);

        // Find risks by category
        List<Risk> technicalRisks = riskRepository.findByCategory("technical");
        assertEquals(1, technicalRisks.size());
        assertEquals("Technical Risk 1", technicalRisks.get(0).getTitle());
    }

    @Test
    void testFindRisksByStatus() {
        Risk risk1 = new Risk();
        risk1.setTitle("Open Risk");
        risk1.setRiskScore(0.5);
        risk1.setStatus("OPEN");
        risk1.setDetectedDate(LocalDate.now());
        riskRepository.save(risk1);

        Risk risk2 = new Risk();
        risk2.setTitle("Mitigated Risk");
        risk2.setRiskScore(0.3);
        risk2.setStatus("MITIGATED");
        risk2.setDetectedDate(LocalDate.now());
        riskRepository.save(risk2);

        List<Risk> openRisks = riskRepository.findByStatus("OPEN");
        assertEquals(1, openRisks.size());
        assertEquals("Open Risk", openRisks.get(0).getTitle());
    }
}