package com.org.software;

import com.fasterxml.jackson.databind.JsonNode;
import com.org.software.support.ApiTestSupport;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MvcResult;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ReportingApiIntegrationTest extends ApiTestSupport {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private EntityManager entityManager;

    @Test
    void reportsAndExportsReflectRealDatabaseData() throws Exception {
        UUID operationalId = createSoftware("سامانه عملیاتی یکپارچه", "واحد فناوری اطلاعات",
                "عملیاتی", "HIGH");
        UUID developingId = createSoftware("سامانه در حال توسعه", "واحد فناوری اطلاعات",
                "در حال توسعه", "MEDIUM");

        String templateBody = """
                {
                  "title": "قالب ارزیابی پایداری",
                  "description": "قالب آزمون گزارش‌گیری",
                  "categories": [
                    {
                      "code": "RE",
                      "title": "الزامات",
                      "displayOrder": 0,
                      "questions": [
                        {
                          "questionText": "آیا الزامات مستند شده‌اند؟",
                          "answerType": "boolean",
                          "isRequired": true,
                          "displayOrder": 0
                        }
                      ]
                    }
                  ]
                }
                """;
        mockMvc.perform(post("/v1/checklist/templates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(templateBody))
                .andExpect(status().isCreated());

        MvcResult technologyResult = mockMvc.perform(post("/v1/technology/catalog")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Spring Boot",
                                "category", "framework",
                                "recommendedVersion", "3.4.3",
                                "supportStatus", "supported"))))
                .andExpect(status().isCreated())
                .andReturn();
        UUID technologyId = readId(technologyResult);

        mockMvc.perform(post("/v1/software/{id}/technologies", operationalId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "technologyId", technologyId,
                                "versionUsed", "3.4.3",
                                "usageDescription", "سرویس گزارش‌گیری"))))
                .andExpect(status().isCreated());

        jdbcTemplate.update(
                "insert into risks (title, description, risk_score, category, status, detected_date, software_id) "
                        + "values (?, ?, ?, ?, ?, ?, ?)",
                "ریسک امنیتی بالا", "توضیح ریسک", 0.92, "security", "OPEN",
                LocalDate.of(2026, 12, 1), operationalId);
        jdbcTemplate.update(
                "insert into risks (title, description, risk_score, category, status, detected_date, software_id) "
                        + "values (?, ?, ?, ?, ?, ?, ?)",
                "ریسک بسته‌شده", "توضیح ریسک", 0.99, "security", "CLOSED",
                LocalDate.of(2026, 11, 1), operationalId);
        jdbcTemplate.update(
                "insert into risks (title, description, risk_score, category, status, detected_date, software_id) "
                        + "values (?, ?, ?, ?, ?, ?, ?)",
                "ریسک پایین", "توضیح ریسک", 0.20, "performance", "OPEN",
                LocalDate.of(2026, 10, 1), developingId);

        jdbcTemplate.update(
                "insert into technical_debt (software_id, title, debt_type, estimated_fix_cost, priority, status, is_active) "
                        + "values (?, ?, ?, ?, ?, ?, true)",
                operationalId, "ارتقای فریم‌ورک", "UPGRADE", new BigDecimal("120.50"), "HIGH", "OPEN");
        jdbcTemplate.update(
                "insert into technical_debt (software_id, title, debt_type, estimated_fix_cost, priority, status, is_active) "
                        + "values (?, ?, ?, ?, ?, ?, true)",
                developingId, "پوشش تست", "TESTING", new BigDecimal("30.00"), "MEDIUM", "RESOLVED");

        // Ensure JPA-managed writes from the API calls are visible to the JDBC reporting queries.
        entityManager.flush();

        mockMvc.perform(get("/v1/reports/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalSoftware").value(2))
                .andExpect(jsonPath("$.data.operationalSoftware").value(1))
                .andExpect(jsonPath("$.data.inProgressSoftware").value(1))
                .andExpect(jsonPath("$.data.proposedSoftware").value(0))
                .andExpect(jsonPath("$.data.retiredOrStoppedSoftware").value(0))
                .andExpect(jsonPath("$.data.checklistTemplateCount").value(1))
                .andExpect(jsonPath("$.data.lifecycleDistribution[?(@.status=='عملیاتی')].count").value(1))
                .andExpect(jsonPath("$.data.importanceDistribution[?(@.level=='HIGH')].count").value(1))
                .andExpect(jsonPath("$.data.recentSoftware.length()").value(2));

        mockMvc.perform(get("/v1/reports/software-by-unit"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[?(@.unit=='واحد فناوری اطلاعات')].count").value(2))
                .andExpect(jsonPath("$.data[0].percent").value(100));

        mockMvc.perform(get("/v1/reports/technology-distribution"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].technology").value("Spring Boot"))
                .andExpect(jsonPath("$.data[0].category").value("framework"))
                .andExpect(jsonPath("$.data[0].count").value(1));

        mockMvc.perform(get("/v1/reports/high-risks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].title").value("ریسک امنیتی بالا"))
                .andExpect(jsonPath("$.data[0].softwareCode").isNotEmpty());

        mockMvc.perform(get("/v1/reports/high-risks").param("minScore", "0.0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].riskScore").value(0.92));

        mockMvc.perform(get("/v1/reports/technical-debts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalItems").value(2))
                .andExpect(jsonPath("$.data.openItems").value(1))
                .andExpect(jsonPath("$.data.totalEstimatedCost").value(150.5))
                .andExpect(jsonPath("$.data.items[0].title").value("ارتقای فریم‌ورک"));

        byte[] softwareXlsx = mockMvc.perform(get("/v1/reports/export/excel")
                        .param("reportType", "software"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsByteArray();
        String softwareSheet = readZipEntry(softwareXlsx, "xl/worksheets/sheet1.xml");
        assertThat(softwareSheet).contains("سامانه عملیاتی یکپارچه", "SW-");

        byte[] dashboardXlsx = mockMvc.perform(get("/v1/reports/export/excel")
                        .param("reportType", "dashboard"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsByteArray();
        assertThat(readZipEntry(dashboardXlsx, "xl/worksheets/sheet1.xml"))
                .contains("Total Software", "Checklist Template Count");

        byte[] checklistXlsx = mockMvc.perform(get("/v1/reports/export/excel")
                        .param("reportType", "checklist"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsByteArray();
        assertThat(readZipEntry(checklistXlsx, "xl/worksheets/sheet1.xml"))
                .contains("قالب ارزیابی پایداری");

        byte[] dashboardPdf = mockMvc.perform(get("/v1/reports/export/pdf")
                        .param("reportType", "dashboard"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsByteArray();
        String dashboardPdfText = new String(dashboardPdf, StandardCharsets.ISO_8859_1);
        assertThat(dashboardPdfText)
                .startsWith("%PDF-1.4")
                .contains("Total software: 2", "Operational: 1");

        byte[] softwarePdf = mockMvc.perform(get("/v1/reports/export/pdf")
                        .param("reportType", "software"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsByteArray();
        assertThat(new String(softwarePdf, StandardCharsets.ISO_8859_1))
                .contains("Total software: 2")
                .contains(" | ");
    }

    private UUID createSoftware(String nameFa, String ownerUnit, String lifecycleStatus, String importance)
            throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
                "nameFa", nameFa,
                "nameEn", "Integration Software",
                "ownerUnit", ownerUnit,
                "lifecycleStatus", lifecycleStatus,
                "importanceLevel", importance));
        MvcResult result = mockMvc.perform(post("/v1/software")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsByteArray());
        assertThat(root.path("success").asBoolean()).isTrue();
        return readId(result);
    }

    private String readZipEntry(byte[] zipBytes, String entryName) throws Exception {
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
