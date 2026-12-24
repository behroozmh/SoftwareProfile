package com.org.software.risk;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RiskServiceTest {

    @Mock
    private RiskRepository riskRepository;

    @InjectMocks
    private RiskService riskService;

    @Test
    void createRiskSetsAllFieldsAndDate() {
        when(riskRepository.save(any(Risk.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Risk risk = riskService.createRisk("Risk 1", "Desc", 0.75, "security", "OPEN", "SW-1");

        assertThat(risk.getTitle()).isEqualTo("Risk 1");
        assertThat(risk.getDescription()).isEqualTo("Desc");
        assertThat(risk.getRiskScore()).isEqualTo(0.75);
        assertThat(risk.getCategory()).isEqualTo("security");
        assertThat(risk.getStatus()).isEqualTo("OPEN");
        assertThat(risk.getDetectedDate()).isNotNull();
        verify(riskRepository).save(any(Risk.class));
    }

    @Test
    void updateRiskUpdatesExistingRisk() {
        Risk existing = new Risk();
        existing.setId(1L);
        existing.setTitle("Old");
        when(riskRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(riskRepository.save(existing)).thenReturn(existing);

        Risk updated = riskService.updateRisk(1L, "New", "New desc", 0.5, "technical", "MITIGATED");

        assertThat(updated).isNotNull();
        assertThat(updated.getTitle()).isEqualTo("New");
        assertThat(updated.getRiskScore()).isEqualTo(0.5);
        assertThat(updated.getStatus()).isEqualTo("MITIGATED");
    }

    @Test
    void updateRiskReturnsNullWhenMissing() {
        when(riskRepository.findById(99L)).thenReturn(Optional.empty());
        assertThat(riskService.updateRisk(99L, "x", "y", 0.1, "c", "OPEN")).isNull();
    }

    @Test
    void queriesDelegateToRepository() {
        Risk risk = new Risk();
        risk.setTitle("Open Risk");
        when(riskRepository.findByCategory("technical")).thenReturn(List.of(risk));
        when(riskRepository.findByStatus("OPEN")).thenReturn(List.of(risk));
        when(riskRepository.findByRiskScoreGreaterThanEqual(0.5)).thenReturn(List.of(risk));
        when(riskRepository.findBySoftwareCode("SW-1")).thenReturn(List.of(risk));
        when(riskRepository.findByTitle("Open Risk")).thenReturn(Optional.of(risk));

        assertThat(riskService.getRisksByCategory("technical")).hasSize(1);
        assertThat(riskService.getRisksByStatus("OPEN")).hasSize(1);
        assertThat(riskService.getRisksByScoreGreaterThan(0.5)).hasSize(1);
        assertThat(riskService.getRisksBySoftwareCode("SW-1")).hasSize(1);
        assertThat(riskService.getRiskByTitle("Open Risk")).isNotNull();
    }

    @Test
    void deleteRiskDelegatesToRepository() {
        riskService.deleteRisk(7L);
        verify(riskRepository).deleteById(7L);
    }
}
