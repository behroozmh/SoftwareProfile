package com.org.software.reporting;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ReportingControllersTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(
                new DashboardController(),
                new AnalyticalReportController(),
                new RiskTechnicalDebtReportController(),
                new ReportExportController(new ExcelExportService(), new PdfExportService())
        ).build();
    }

    @Test
    void dashboardReturnsAggregatedShape() throws Exception {
        mockMvc.perform(get("/v1/reports/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.totalSoftware").exists())
                .andExpect(jsonPath("$.data.lifecycleDistribution").isArray());
    }

    @Test
    void softwareByUnitReturnsList() throws Exception {
        mockMvc.perform(get("/v1/reports/software-by-unit"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void technologyDistributionReturnsList() throws Exception {
        mockMvc.perform(get("/v1/reports/technology-distribution"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void riskAndDebtReportsRespond() throws Exception {
        mockMvc.perform(get("/v1/reports/high-risks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray());
        mockMvc.perform(get("/v1/reports/technical-debts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalItems").value(0));
    }

    @Test
    void excelExportReturnsWorkbook() throws Exception {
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
    }

    @Test
    void pdfExportReturnsPdfDocument() throws Exception {
        byte[] body = mockMvc.perform(get("/v1/reports/export/pdf").param("reportType", "dashboard"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "attachment; filename=\"dashboard-report.pdf\""))
                .andExpect(content().contentType("application/pdf"))
                .andReturn().getResponse().getContentAsByteArray();
        assertThat(new String(body)).startsWith("%PDF-1.4");
        assertThat(new String(body)).endsWith("%%EOF");
    }

    @Test
    void excelServiceProducesValidZipEntries() {
        byte[] xlsx = new ExcelExportService().exportToExcel("Test", List.of(
                List.of("Name", "Value"),
                List.of("A&B", "1")
        ));
        assertThat(xlsx.length).isGreaterThan(100);
    }

    @Test
    void pdfExportEscapesReservedCharacters() {
        byte[] pdf = new PdfExportService().exportToPdf("Title (test)", List.of("a\\b(c)"));
        String text = new String(pdf);
        assertThat(text).contains("Title \\(test\\)");
        assertThat(text).contains("a\\\\b\\(c\\)");
    }
}
