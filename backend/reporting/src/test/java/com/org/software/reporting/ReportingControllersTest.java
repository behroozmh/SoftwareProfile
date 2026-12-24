package com.org.software.reporting;

import com.org.software.reporting.ReportDtos.DashboardReport;
import com.org.software.reporting.ReportDtos.HighRiskItem;
import com.org.software.reporting.ReportDtos.ImportanceCount;
import com.org.software.reporting.ReportDtos.LifecycleCount;
import com.org.software.reporting.ReportDtos.ReportExportData;
import com.org.software.reporting.ReportDtos.TechnicalDebtReport;
import com.org.software.reporting.ReportDtos.TechnologyCount;
import com.org.software.reporting.ReportDtos.UnitCount;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ReportingControllersTest {

    private ReportingService reportingService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        reportingService = mock(ReportingService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(
                new DashboardController(reportingService),
                new AnalyticalReportController(reportingService),
                new RiskTechnicalDebtReportController(reportingService),
                new ReportExportController(reportingService, new ExcelExportService(), new PdfExportService())
        ).build();
    }

    @Test
    void dashboardReturnsAggregatedShapeFromService() throws Exception {
        when(reportingService.getDashboard()).thenReturn(new DashboardReport(
                12, 6, 3, 2, 1, 4,
                List.of(new LifecycleCount("عملیاتی", 6, 50)),
                List.of(new ImportanceCount("HIGH", 7)),
                List.of()));

        mockMvc.perform(get("/v1/reports/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.totalSoftware").value(12))
                .andExpect(jsonPath("$.data.operationalSoftware").value(6))
                .andExpect(jsonPath("$.data.inProgressSoftware").value(3))
                .andExpect(jsonPath("$.data.retiredOrStoppedSoftware").value(2))
                .andExpect(jsonPath("$.data.proposedSoftware").value(1))
                .andExpect(jsonPath("$.data.checklistTemplateCount").value(4))
                .andExpect(jsonPath("$.data.lifecycleDistribution[0].status").value("عملیاتی"))
                .andExpect(jsonPath("$.data.lifecycleDistribution[0].percent").value(50))
                .andExpect(jsonPath("$.data.importanceDistribution[0].level").value("HIGH"));
    }

    @Test
    void softwareByUnitReturnsList() throws Exception {
        when(reportingService.getSoftwareByUnit()).thenReturn(List.of(new UnitCount("واحد فناوری", 3, 75)));

        mockMvc.perform(get("/v1/reports/software-by-unit"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].unit").value("واحد فناوری"))
                .andExpect(jsonPath("$.data[0].count").value(3));
    }

    @Test
    void technologyDistributionReturnsList() throws Exception {
        when(reportingService.getTechnologyDistribution())
                .thenReturn(List.of(new TechnologyCount("Spring Boot", "framework", 4)));

        mockMvc.perform(get("/v1/reports/technology-distribution"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].technology").value("Spring Boot"))
                .andExpect(jsonPath("$.data[0].category").value("framework"))
                .andExpect(jsonPath("$.data[0].count").value(4));
    }

    @Test
    void riskAndDebtReportsUseDefaultThresholdAndExplicitScore() throws Exception {
        when(reportingService.getHighRisks(0.7)).thenReturn(List.of(new HighRiskItem(
                1L, "High risk", "desc", 0.9, "security", "OPEN", null, null, "SW-000001", "سامانه")));
        when(reportingService.getHighRisks(0.95)).thenReturn(List.of());
        when(reportingService.getTechnicalDebts()).thenReturn(new TechnicalDebtReport(
                3, 2, new BigDecimal("120.50"), List.of()));

        mockMvc.perform(get("/v1/reports/high-risks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].title").value("High risk"))
                .andExpect(jsonPath("$.data[0].riskScore").value(0.9));
        verify(reportingService).getHighRisks(0.7);

        mockMvc.perform(get("/v1/reports/high-risks").param("minScore", "0.95"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isEmpty());
        verify(reportingService).getHighRisks(0.95);

        mockMvc.perform(get("/v1/reports/technical-debts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalItems").value(3))
                .andExpect(jsonPath("$.data.openItems").value(2))
                .andExpect(jsonPath("$.data.totalEstimatedCost").value(120.5));
    }

    @Test
    void excelExportReturnsWorkbookWithServiceRows() throws Exception {
        when(reportingService.buildExport("software")).thenReturn(new ReportExportData(
                "Software Report", "Software",
                List.of(List.of("Code", "Name"), List.of("SW-000001", "سامانه یکپارچه")),
                List.of("Total software: 1")));

        byte[] body = mockMvc.perform(get("/v1/reports/export/excel").param("reportType", "software"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "attachment; filename=\"software-report.xlsx\""))
                .andExpect(content().contentType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .andReturn().getResponse().getContentAsByteArray();
        assertThat(body).isNotEmpty();
        // ZIP local file header magic bytes PK
        assertThat(body[0]).isEqualTo((byte) 'P');
        assertThat(body[1]).isEqualTo((byte) 'K');
        assertThat(readEntry(body, "xl/worksheets/sheet1.xml"))
                .contains("SW-000001")
                .contains("سامانه یکپارچه");
    }

    @Test
    void pdfExportReturnsPdfDocumentWithServiceLines() throws Exception {
        when(reportingService.buildExport("dashboard")).thenReturn(new ReportExportData(
                "Dashboard Report", "Dashboard",
                List.of(List.of("Metric", "Value")),
                List.of("Total software: 12")));

        byte[] body = mockMvc.perform(get("/v1/reports/export/pdf").param("reportType", "dashboard"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "attachment; filename=\"dashboard-report.pdf\""))
                .andExpect(content().contentType("application/pdf"))
                .andReturn().getResponse().getContentAsByteArray();
        String text = new String(body, StandardCharsets.ISO_8859_1);
        assertThat(text).startsWith("%PDF-1.4");
        assertThat(text).contains("Total software: 12");
        assertThat(text).endsWith("%%EOF");
    }

    @Test
    void exportFallsBackToSafeFilenameForUnexpectedType() throws Exception {
        when(reportingService.buildExport("bad/type")).thenReturn(new ReportExportData(
                "SoftwareProfile Report", "Software",
                List.of(List.of("Report", "Value")),
                List.of("Total software: 0")));

        mockMvc.perform(get("/v1/reports/export/excel").param("reportType", "bad/type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "attachment; filename=\"badtype-report.xlsx\""));
    }

    @Test
    void excelServiceProducesValidZipEntries() throws Exception {
        byte[] xlsx = new ExcelExportService().exportToExcel("Test", List.of(
                List.of("Name", "Value"),
                List.of("A&B", "1")
        ));
        assertThat(xlsx.length).isGreaterThan(100);
        assertThat(readEntry(xlsx, "xl/worksheets/sheet1.xml")).contains("A&amp;B");
    }

    @Test
    void pdfExportEscapesReservedCharacters() {
        byte[] pdf = new PdfExportService().exportToPdf("Title (test)", List.of("a\\b(c)"));
        String text = new String(pdf, StandardCharsets.ISO_8859_1);
        assertThat(text).contains("Title \\(test\\)");
        assertThat(text).contains("a\\\\b\\(c\\)");
    }

    private String readEntry(byte[] zipBytes, String entryName) throws Exception {
        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(zipBytes))) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                if (entry.getName().equals(entryName)) {
                    return new String(zip.readAllBytes(), StandardCharsets.UTF_8);
                }
            }
        }
        throw new AssertionError("Missing zip entry: " + entryName);
    }
}
