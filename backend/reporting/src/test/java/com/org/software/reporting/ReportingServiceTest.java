package com.org.software.reporting;

import com.org.software.checklist.entity.ChecklistTemplate;
import com.org.software.checklist.repository.ChecklistTemplateRepository;
import com.org.software.reporting.ReportDtos.DashboardReport;
import com.org.software.reporting.ReportDtos.HighRiskItem;
import com.org.software.reporting.ReportDtos.ImportanceCount;
import com.org.software.reporting.ReportDtos.LifecycleCount;
import com.org.software.reporting.ReportDtos.RecentSoftware;
import com.org.software.reporting.ReportDtos.ReportExportData;
import com.org.software.reporting.ReportDtos.TechnicalDebtItem;
import com.org.software.reporting.ReportDtos.TechnicalDebtReport;
import com.org.software.reporting.ReportDtos.TechnologyCount;
import com.org.software.reporting.ReportDtos.UnitCount;
import com.org.software.risk.Risk;
import com.org.software.risk.RiskRepository;
import com.org.software.software.entity.Software;
import com.org.software.software.repository.SoftwareRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ReportingServiceTest {

    private SoftwareRepository softwareRepository;
    private ChecklistTemplateRepository checklistTemplateRepository;
    private RiskRepository riskRepository;
    private JdbcTemplate jdbcTemplate;
    private ReportingService service;

    @BeforeEach
    void setUp() {
        softwareRepository = mock(SoftwareRepository.class);
        checklistTemplateRepository = mock(ChecklistTemplateRepository.class);
        riskRepository = mock(RiskRepository.class);
        jdbcTemplate = mock(JdbcTemplate.class);
        service = new ReportingService(
                softwareRepository, checklistTemplateRepository, riskRepository, jdbcTemplate);
    }

    @Test
    void dashboardAggregatesLifecycleImportanceAndRecentSoftware() {
        stubDashboardSummary(6, 2, 2, 1, 1, 3);
        stubLifecycle(List.of(
                new LifecycleCount("عملیاتی", 2, 0),
                new LifecycleCount("در حال تحلیل", 1, 0),
                new LifecycleCount("در حال توسعه", 1, 0),
                new LifecycleCount("پیشنهادی", 1, 0),
                new LifecycleCount("بازنشسته", 1, 0)));
        stubImportance(List.of(
                new ImportanceCount("HIGH", 3),
                new ImportanceCount("MEDIUM", 1),
                new ImportanceCount("LOW", 1),
                new ImportanceCount("CRITICAL", 1)));
        stubRecent(List.of(
                recent("SW-000001"), recent("SW-000002"), recent("SW-000003"),
                recent("SW-000004"), recent("SW-000005")));

        DashboardReport report = service.getDashboard();

        assertThat(report.totalSoftware()).isEqualTo(6);
        assertThat(report.operationalSoftware()).isEqualTo(2);
        assertThat(report.inProgressSoftware()).isEqualTo(2);
        assertThat(report.retiredOrStoppedSoftware()).isEqualTo(1);
        assertThat(report.proposedSoftware()).isEqualTo(1);
        assertThat(report.checklistTemplateCount()).isEqualTo(3);
        assertThat(report.lifecycleDistribution().get(0).status()).isEqualTo("عملیاتی");
        assertThat(report.lifecycleDistribution().get(0).count()).isEqualTo(2);
        assertThat(report.lifecycleDistribution().get(0).percent()).isEqualTo(33);
        assertThat(report.importanceDistribution().get(0).level()).isEqualTo("HIGH");
        assertThat(report.importanceDistribution().get(0).count()).isEqualTo(3);
        assertThat(report.recentSoftware())
                .extracting(RecentSoftware::code)
                .containsExactly("SW-000001", "SW-000002", "SW-000003", "SW-000004", "SW-000005");
        verify(jdbcTemplate).queryForMap(anyString());
    }

    @Test
    void dashboardHandlesEmptyPortfolio() {
        stubDashboardSummary(0, 0, 0, 0, 0, 0);
        stubLifecycle(List.of());
        stubImportance(List.of());
        stubRecent(List.of());

        DashboardReport report = service.getDashboard();

        assertThat(report.totalSoftware()).isZero();
        assertThat(report.lifecycleDistribution()).isEmpty();
        assertThat(report.importanceDistribution()).isEmpty();
        assertThat(report.recentSoftware()).isEmpty();
    }

    @Test
    void softwareByUnitGroupsUnknownUnitsAndSortsByCount() {
        when(jdbcTemplate.query(
                ArgumentMatchers.<String>argThat(sql -> sql != null
                        && sql.contains("owner_unit") && sql.contains("GROUP BY 1")),
                ArgumentMatchers.<RowMapper<UnitCount>>any()))
                .thenReturn(List.of(
                        new UnitCount("Unit A", 2, 0),
                        new UnitCount("Unit B", 1, 0),
                        new UnitCount(ReportingService.UNKNOWN, 1, 0)));

        var units = service.getSoftwareByUnit();

        assertThat(units).hasSize(3);
        assertThat(units.get(0).unit()).isEqualTo("Unit A");
        assertThat(units.get(0).count()).isEqualTo(2);
        assertThat(units.get(0).percent()).isEqualTo(50);
        assertThat(units).anyMatch(item -> item.unit().equals(ReportingService.UNKNOWN) && item.count() == 1);
    }

    @Test
    void technologyDistributionReadsRowsFromQuery() {
        List<TechnologyCount> rows = List.of(new TechnologyCount("Spring Boot", "framework", 4));
        when(jdbcTemplate.query(anyString(), ArgumentMatchers.<RowMapper<TechnologyCount>>any()))
                .thenReturn(rows);

        assertThat(service.getTechnologyDistribution()).isEqualTo(rows);
        verify(jdbcTemplate).query(anyString(),
                ArgumentMatchers.<RowMapper<TechnologyCount>>any());
    }

    @Test
    void highRisksFiltersByThresholdAndOpenStatus() {
        Software software = software("SW-000001", "سامانه", "عملیاتی", "HIGH", "Unit A", null);
        Risk highOpen = risk(1L, "Open high", 0.9, "OPEN", software);
        Risk highClosed = risk(2L, "Closed high", 0.95, "closed", software);
        Risk highMitigated = risk(3L, "Mitigated", 0.8, "MITIGATED", software);
        Risk medium = risk(4L, "Medium", 0.5, "OPEN", software);
        Risk noScore = risk(5L, "No score", null, "OPEN", software);
        Risk noSoftware = risk(6L, "No software", 0.75, "in_progress", null);
        when(riskRepository.findAll()).thenReturn(
                Arrays.asList(highOpen, highClosed, highMitigated, medium, noScore, noSoftware));

        List<HighRiskItem> risks = service.getHighRisks(0.7);

        assertThat(risks).extracting(HighRiskItem::id).containsExactly(1L, 6L);
        assertThat(risks.get(0).softwareCode()).isEqualTo("SW-000001");
        assertThat(risks.get(0).softwareName()).isEqualTo("سامانه");
        assertThat(risks.get(1).softwareCode()).isNull();
        assertThat(service.getHighRisks(0.95)).isEmpty();
    }

    @Test
    void getHighRisksExcludesClosedRisksAboveThreshold() {
        Risk closed = risk(10L, "closed", 0.99, "CLOSED", null);
        when(riskRepository.findAll()).thenReturn(List.of(closed));

        assertThat(service.getHighRisks(0.7)).isEmpty();
    }

    @Test
    void technicalDebtsAggregatesCostsAndOpenItems() {
        List<TechnicalDebtItem> items = List.of(
                debt("1", "Legacy framework", new BigDecimal("100.50"), "OPEN", LocalDate.of(2026, 6, 1)),
                debt("2", "Missing tests", new BigDecimal("20.00"), "IN_PROGRESS", null),
                debt("3", "Fixed issue", null, "RESOLVED", null));
        when(jdbcTemplate.query(anyString(), ArgumentMatchers.<RowMapper<TechnicalDebtItem>>any()))
                .thenReturn(items);

        TechnicalDebtReport report = service.getTechnicalDebts();

        assertThat(report.totalItems()).isEqualTo(3);
        assertThat(report.openItems()).isEqualTo(2);
        assertThat(report.totalEstimatedCost()).isEqualByComparingTo("120.50");
        assertThat(report.items()).hasSize(3);
    }

    @Test
    void buildSoftwareExportIncludesRowsAndPdfSummary() {
        Software first = software("SW-000001", "سامانه یکپارچه", "عملیاتی", "HIGH",
                "Unit A", LocalDateTime.of(2026, 1, 1, 10, 0));
        first.setNameEn("Integrated System");
        Software second = software("SW-000002", "سامانه دوم", "در حال توسعه", "MEDIUM",
                "Unit B", LocalDateTime.of(2026, 1, 2, 10, 0));
        when(softwareRepository.findByIsActiveTrue()).thenReturn(List.of(second, first));
        stubDashboardSummary(2, 1, 1, 0, 0, 2);
        stubLifecycle(List.of(
                new LifecycleCount("عملیاتی", 1, 0),
                new LifecycleCount("در حال توسعه", 1, 0)));
        stubImportance(List.of());
        stubRecent(List.of());

        ReportExportData data = service.buildExport("software");

        assertThat(data.title()).isEqualTo("Software Report");
        assertThat(data.sheetName()).isEqualTo("Software");
        assertThat(data.rows()).hasSize(3);
        assertThat(data.rows().get(1)).contains("SW-000001", "سامانه یکپارچه", "Integrated System", "عملیاتی");
        assertThat(data.pdfLines()).contains(
                "Total software: 2",
                "Operational: 1",
                "In progress: 1",
                "SW-000001 | Integrated System | عملیاتی");
    }

    @Test
    void buildChecklistExportListsOnlyActiveTemplates() {
        ChecklistTemplate active = new ChecklistTemplate();
        active.setId(UUID.randomUUID());
        active.setTitle("چک‌لیست ارزیابی");
        active.setVersion(2);
        active.setIsActive(true);
        active.setCreatedDate(LocalDateTime.of(2026, 2, 1, 9, 0));
        ChecklistTemplate inactive = new ChecklistTemplate();
        inactive.setTitle("قدیمی");
        inactive.setVersion(1);
        inactive.setIsActive(false);
        when(checklistTemplateRepository.findAll()).thenReturn(List.of(inactive, active));

        ReportExportData data = service.buildExport("checklist");

        assertThat(data.title()).isEqualTo("Checklist Report");
        assertThat(data.rows()).hasSize(2);
        assertThat(data.rows().get(1)).contains("چک‌لیست ارزیابی", "2", "true");
        assertThat(data.pdfLines()).contains("Total checklist templates: 1");
    }

    @Test
    void buildDashboardExportIncludesMetricsAndDistribution() {
        stubDashboardSummary(1, 1, 0, 0, 0, 4);
        stubLifecycle(List.of(new LifecycleCount("عملیاتی", 1, 0)));
        stubImportance(List.of(new ImportanceCount("HIGH", 1)));
        stubRecent(List.of());

        ReportExportData data = service.buildExport("dashboard");

        assertThat(data.title()).isEqualTo("Dashboard Report");
        assertThat(data.rows()).contains(List.of("Total Software", "1"));
        assertThat(data.rows()).contains(List.of("Checklist Template Count", "4"));
        assertThat(data.rows()).anyMatch(row -> row.get(0).equals("عملیاتی"));
        assertThat(data.pdfLines()).contains("Total software: 1", "Checklist templates: 4");
    }

    @Test
    void unknownReportTypeFallsBackToSoftwareReport() {
        when(softwareRepository.findByIsActiveTrue()).thenReturn(List.of());
        stubDashboardSummary(0, 0, 0, 0, 0, 0);
        stubLifecycle(List.of());
        stubImportance(List.of());
        stubRecent(List.of());

        ReportExportData data = service.buildExport("something-else");

        assertThat(data.title()).isEqualTo("SoftwareProfile Report");
        assertThat(data.sheetName()).isEqualTo("Software");
        assertThat(data.pdfLines()).contains("Total software: 0");
    }

    private void stubDashboardSummary(long total, long operational, long inProgress,
                                      long retiredOrStopped, long proposed, long templates) {
        when(jdbcTemplate.queryForMap(anyString())).thenReturn(Map.of(
                "total", total,
                "operational", operational,
                "in_progress", inProgress,
                "retired_or_stopped", retiredOrStopped,
                "proposed", proposed,
                "checklist_template_count", templates));
    }

    private void stubLifecycle(List<LifecycleCount> rows) {
        when(jdbcTemplate.query(
                ArgumentMatchers.<String>argThat(sql -> sql != null
                        && sql.contains("lifecycle_status") && sql.contains("GROUP BY 1")),
                ArgumentMatchers.<RowMapper<LifecycleCount>>any()))
                .thenReturn(rows);
    }

    private void stubImportance(List<ImportanceCount> rows) {
        when(jdbcTemplate.query(
                ArgumentMatchers.<String>argThat(sql -> sql != null
                        && sql.contains("importance_level") && sql.contains("GROUP BY 1")),
                ArgumentMatchers.<RowMapper<ImportanceCount>>any()))
                .thenReturn(rows);
    }

    private void stubRecent(List<RecentSoftware> rows) {
        when(jdbcTemplate.query(
                ArgumentMatchers.<String>argThat(sql -> sql != null
                        && sql.contains("ORDER BY created_date")),
                ArgumentMatchers.<RowMapper<RecentSoftware>>any()))
                .thenReturn(rows);
    }

    private RecentSoftware recent(String code) {
        return new RecentSoftware(UUID.randomUUID(), code, "سامانه " + code, null,
                "عملیاتی", "HIGH", "Unit A", LocalDateTime.of(2026, 1, 1, 10, 0));
    }

    private Software software(String code, String nameFa, String status, String importance,
                              String ownerUnit, LocalDateTime createdDate) {
        Software software = new Software();
        software.setId(UUID.randomUUID());
        software.setCode(code);
        software.setNameFa(nameFa);
        software.setLifecycleStatus(status);
        software.setImportanceLevel(importance);
        software.setOwnerUnit(ownerUnit);
        software.setIsActive(true);
        software.setCreatedDate(createdDate);
        return software;
    }

    private Risk risk(Long id, String title, Double score, String status, Software software) {
        Risk risk = new Risk();
        risk.setId(id);
        risk.setTitle(title);
        risk.setRiskScore(score);
        risk.setStatus(status);
        risk.setSoftware(software);
        return risk;
    }

    private TechnicalDebtItem debt(String id, String title, BigDecimal cost, String status, LocalDate planDate) {
        return new TechnicalDebtItem(id, title, null, "CODE", null, cost, "HIGH", "owner",
                planDate, status, "SW-000001", "سامانه");
    }
}
