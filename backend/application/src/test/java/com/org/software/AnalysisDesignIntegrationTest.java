package com.org.software;

import com.fasterxml.jackson.databind.JsonNode;
import com.org.software.support.ApiTestSupport;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AnalysisDesignIntegrationTest extends ApiTestSupport {

    @Test
    void elevenCategoriesUpdateAndDocumentLinkWork() throws Exception {
        UUID softwareId = createSoftware("سامانه تحلیل و طراحی");

        MvcResult overview = mockMvc.perform(get("/v1/analysis/{softwareId}", softwareId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.sections.length()").value(11))
                .andExpect(jsonPath("$.data.sections[0].category").value("BA"))
                .andExpect(jsonPath("$.data.sections[0].title").value("شناخت کسب‌وکار"))
                .andExpect(jsonPath("$.data.sections[10].category").value("DE"))
                .andReturn();
        JsonNode sections = objectMapper.readTree(overview.getResponse().getContentAsByteArray())
                .path("data").path("sections");
        assertThat(sections.findValuesAsText("category"))
                .containsExactly("BA", "RE", "PR", "AR", "MD", "DB", "AP", "SE", "UI", "TS", "DE");

        mockMvc.perform(put("/v1/analysis/{softwareId}/{category}", softwareId, "ba")
                        .header("X-Dev-User", "test-admin")
                        .header("X-Dev-Roles", "ADMIN")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "content", "شرح کامل شناخت کسب‌وکار"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.category").value("BA"))
                .andExpect(jsonPath("$.data.title").value("شناخت کسب‌وکار"))
                .andExpect(jsonPath("$.data.content").value("شرح کامل شناخت کسب‌وکار"))
                .andExpect(jsonPath("$.data.updatedBy").value("test-admin"));

        mockMvc.perform(put("/v1/analysis/{softwareId}/{category}", softwareId, "INVALID")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("content", "test"))))
                .andExpect(status().isBadRequest());

        // upload document then link to BA category
        MockMultipartFile file = new MockMultipartFile("file", "business-analysis.pdf",
                "application/pdf", "مستند تحلیل".getBytes(StandardCharsets.UTF_8));
        MvcResult uploadResult = mockMvc.perform(multipart("/v1/documents/upload")
                        .file(file)
                        .param("softwareId", softwareId.toString())
                        .param("title", "سند تحلیل کسب‌وکار")
                        .param("documentType", "BA"))
                .andExpect(status().isCreated())
                .andReturn();
        UUID documentId = readId(uploadResult);

        mockMvc.perform(post("/v1/analysis/{softwareId}/documents", softwareId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "category", "BA",
                                "documentId", documentId))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.category").value("BA"))
                .andExpect(jsonPath("$.data.documentId").value(documentId.toString()));

        mockMvc.perform(get("/v1/analysis/{softwareId}", softwareId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.sections[0].content").value("شرح کامل شناخت کسب‌وکار"))
                .andExpect(jsonPath("$.data.sections[0].documentIds[0]").value(documentId.toString()));

        mockMvc.perform(get("/v1/audit")
                        .param("entityType", "AnalysisDesign")
                        .param("entityId", softwareId.toString()))
                .andExpect(status().isOk());

        // linking a document of another software must fail
        UUID otherSoftwareId = createSoftware("سامانه دیگر");
        mockMvc.perform(post("/v1/analysis/{softwareId}/documents", otherSoftwareId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "category", "RE",
                                "documentId", documentId))))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/v1/analysis/{softwareId}/documents", softwareId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "category", "UNKNOWN",
                                "documentId", documentId))))
                .andExpect(status().isBadRequest());

        mockMvc.perform(put("/v1/analysis/{softwareId}/{category}", softwareId, "AR")
                        .header("X-Dev-Roles", "VIEWER")
                        .header("X-Dev-User", "reader")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("content", "بدون دسترسی"))))
                .andExpect(status().isForbidden());
    }
}
