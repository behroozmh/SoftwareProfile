package com.org.software;

import com.fasterxml.jackson.databind.JsonNode;
import com.org.software.support.ApiTestSupport;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class DocumentApiIntegrationTest extends ApiTestSupport {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void uploadDownloadVersionApproveAndStoreInDatabase() throws Exception {
        UUID softwareId = createSoftware("سامانه مستندات");
        byte[] firstContent = "محتویات نسخه اول".getBytes(StandardCharsets.UTF_8);
        MockMultipartFile firstFile = new MockMultipartFile("file", "requirement.pdf",
                "application/pdf", firstContent);

        MvcResult uploadResult = mockMvc.perform(multipart("/v1/documents/upload")
                        .file(firstFile)
                        .param("softwareId", softwareId.toString())
                        .param("title", "سند نیازمندی‌ها")
                        .param("documentType", "REQUIREMENT"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.title").value("سند نیازمندی‌ها"))
                .andExpect(jsonPath("$.data.latestVersion.versionNumber").value(1))
                .andExpect(jsonPath("$.data.latestVersion.fileType").value("pdf"))
                .andReturn();
        UUID documentId = readId(uploadResult);

        mockMvc.perform(get("/v1/documents")
                        .param("softwareId", softwareId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].id", hasItem(documentId.toString())));

        MvcResult downloadResult = mockMvc.perform(get("/v1/documents/{id}/download", documentId))
                .andExpect(status().isOk())
                .andReturn();
        assertThat(downloadResult.getResponse().getContentAsByteArray()).isEqualTo(firstContent);
        assertThat(downloadResult.getResponse().getContentType()).isEqualTo("application/pdf");
        assertThat(downloadResult.getResponse().getHeader("Content-Disposition"))
                .contains("requirement.pdf");

        byte[] secondContent = "محتویات نسخه دوم".getBytes(StandardCharsets.UTF_8);
        MockMultipartFile secondFile = new MockMultipartFile("file", "requirement-v2.docx",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document", secondContent);
        mockMvc.perform(multipart("/v1/documents/{id}/versions", documentId).file(secondFile))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.versionNumber").value(2))
                .andExpect(jsonPath("$.data.fileName").value("requirement-v2.docx"));

        mockMvc.perform(get("/v1/documents/{id}/versions", documentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].versionNumber").value(2));

        MvcResult firstVersionDownload = mockMvc.perform(get("/v1/documents/{id}/download", documentId)
                        .param("version", "1"))
                .andExpect(status().isOk())
                .andReturn();
        assertThat(firstVersionDownload.getResponse().getContentAsByteArray()).isEqualTo(firstContent);

        mockMvc.perform(put("/v1/documents/{id}/approve", documentId)
                        .header("X-Dev-User", "qa-manager")
                        .header("X-Dev-Roles", "QA_MANAGER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.approvedBy").value("qa-manager"))
                .andExpect(jsonPath("$.data.approvedDate").isNotEmpty());

        Map<String, Object> stored = jdbcTemplate.queryForList(
                "select document_id, file_name, octet_length(file_data) as size from document_version "
                        + "where document_id = ? order by version_number", documentId).get(0);
        assertThat(stored.get("file_name")).isEqualTo("requirement.pdf");
        assertThat(((Number) stored.get("size")).intValue()).isEqualTo(firstContent.length);

        mockMvc.perform(get("/v1/audit")
                        .param("entityType", "SoftwareDocument")
                        .param("entityId", documentId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].action", hasItem("INSERT")))
                .andExpect(jsonPath("$.data[*].action", hasItem("UPDATE")));
    }

    @Test
    void invalidFileTypeAndSizeRejected() throws Exception {
        UUID softwareId = createSoftware("سامانه اعتبارسنجی فایل");
        MockMultipartFile exeFile = new MockMultipartFile("file", "malware.exe",
                "application/octet-stream", "bad".getBytes(StandardCharsets.UTF_8));
        mockMvc.perform(multipart("/v1/documents/upload")
                        .file(exeFile)
                        .param("softwareId", softwareId.toString())
                        .param("title", "فایل نامعتبر"))
                .andExpect(status().isBadRequest());

        MockMultipartFile emptyFile = new MockMultipartFile("file", "empty.pdf",
                "application/pdf", new byte[0]);
        mockMvc.perform(multipart("/v1/documents/upload")
                        .file(emptyFile)
                        .param("softwareId", softwareId.toString())
                        .param("title", "فایل خالی"))
                .andExpect(status().isBadRequest());

        UUID unknownSoftware = UUID.randomUUID();
        MockMultipartFile pdf = new MockMultipartFile("file", "doc.pdf", "application/pdf",
                "content".getBytes(StandardCharsets.UTF_8));
        mockMvc.perform(multipart("/v1/documents/upload")
                        .file(pdf)
                        .param("softwareId", unknownSoftware.toString())
                        .param("title", "نرم‌افزار ناموجود"))
                .andExpect(status().isNotFound());

        MockMultipartFile viewerFile = new MockMultipartFile("file", "doc.pdf", "application/pdf",
                "content".getBytes(StandardCharsets.UTF_8));
        mockMvc.perform(multipart("/v1/documents/upload")
                        .file(viewerFile)
                        .header("X-Dev-Roles", "VIEWER")
                        .header("X-Dev-User", "reader")
                        .param("softwareId", softwareId.toString())
                        .param("title", "بدون دسترسی"))
                .andExpect(status().isForbidden());
    }
}
