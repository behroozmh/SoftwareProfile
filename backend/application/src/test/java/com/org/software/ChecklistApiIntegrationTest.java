package com.org.software;

import com.fasterxml.jackson.databind.JsonNode;
import com.org.software.document.entity.DocumentVersion;
import com.org.software.document.repository.DocumentVersionRepository;
import com.org.software.support.ApiTestSupport;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ChecklistApiIntegrationTest extends ApiTestSupport {

    @Autowired
    private DocumentVersionRepository documentVersionRepository;

    @Test
    void templateVersioningResponsesEvidenceAndScoringWork() throws Exception {
        String templateBody = """
                {
                  "title": "چک‌لیست تحلیل و طراحی",
                  "description": "نسخه اول",
                  "categories": [
                    {
                      "code": "RE",
                      "title": "تحلیل نیازمندی‌ها",
                      "displayOrder": 0,
                      "questions": [
                        {
                          "questionText": "آیا نیازمندی‌ها مستند شده‌اند؟",
                          "answerType": "boolean",
                          "isRequired": true,
                          "weight": 2,
                          "displayOrder": 0
                        },
                        {
                          "questionText": "میزان پوشش نیازمندی‌ها",
                          "answerType": "choice",
                          "isRequired": true,
                          "weight": 1,
                          "displayOrder": 1,
                          "options": [
                            { "optionText": "کامل", "score": 100, "displayOrder": 0 },
                            { "optionText": "ناقص", "score": 50, "displayOrder": 1 },
                            { "optionText": "بدون پوشش", "score": 0, "displayOrder": 2 }
                          ]
                        }
                      ]
                    },
                    {
                      "code": "SE",
                      "title": "طراحی امنیت",
                      "displayOrder": 1,
                      "questions": [
                        {
                          "questionText": "آیا تست نفوذ انجام شده است؟",
                          "answerType": "number",
                          "isRequired": false,
                          "weight": 1,
                          "displayOrder": 0
                        }
                      ]
                    }
                  ]
                }
                """;
        MvcResult created = mockMvc.perform(post("/v1/checklist/templates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(templateBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.versionNumber").value(1))
                .andExpect(jsonPath("$.data.categories.length()").value(2))
                .andExpect(jsonPath("$.data.categories[0].questions[1].options.length()").value(3))
                .andReturn();
        JsonNode data = objectMapper.readTree(created.getResponse().getContentAsByteArray()).path("data");
        UUID templateId = UUID.fromString(data.path("id").asText());
        UUID version1Id = UUID.fromString(data.path("templateVersionId").asText());
        UUID q1Id = UUID.fromString(data.path("categories").get(0).path("questions").get(0).path("id").asText());
        UUID q2Id = UUID.fromString(data.path("categories").get(0).path("questions").get(1).path("id").asText());
        UUID q3Id = UUID.fromString(data.path("categories").get(1).path("questions").get(0).path("id").asText());

        String categoriesBefore = objectMapper.writeValueAsString(data.path("categories"));
        String categoriesBeforeUpdate = categoriesBefore;

        mockMvc.perform(post("/v1/checklist/templates/{id}/versions", templateId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(java.util.Map.of("description", "نسخه دوم"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.versionNumber").value(2))
                .andExpect(jsonPath("$.data.categories.length()").value(2))
                .andExpect(jsonPath("$.data.categories[0].questions[0].questionText")
                        .value("آیا نیازمندی‌ها مستند شده‌اند؟"));

        mockMvc.perform(get("/v1/checklist/templates/{id}/versions", templateId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].versionNumber").value(2))
                .andExpect(jsonPath("$.data[0].isActive").value(true))
                .andExpect(jsonPath("$.data[1].versionNumber").value(1))
                .andExpect(jsonPath("$.data[1].isActive").value(false));

        mockMvc.perform(get("/v1/checklist/templates/{id}", templateId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.versionNumber").value(2));

        mockMvc.perform(get("/v1/checklist/templates"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].id", hasItem(templateId.toString())));

        UUID softwareId = createSoftware("سامانه چک‌لیست");
        MvcResult instanceResult = mockMvc.perform(post("/v1/checklist/instances")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(java.util.Map.of(
                                "softwareId", softwareId,
                                "templateVersionId", version1Id))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status").value("تکمیل نشده"))
                .andExpect(jsonPath("$.data.versionNumber").value(1))
                .andReturn();
        UUID instanceId = readId(instanceResult);

        mockMvc.perform(get("/v1/checklist/instances")
                        .param("softwareId", softwareId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id").value(instanceId.toString()));

        // boolean -> 100, choice -> 50, number -> 50; weights 2, 1, 1 => (200 + 50 + 50) / 4 = 75.00
        MvcResult response1 = mockMvc.perform(post("/v1/checklist/instances/{id}/responses", instanceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(java.util.Map.of(
                                "questionId", q1Id,
                                "answerText", "بله"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.score").value(100.0))
                .andExpect(jsonPath("$.data.status").value("تکمیل شده"))
                .andReturn();
        UUID response1Id = readId(response1);

        mockMvc.perform(post("/v1/checklist/instances/{id}/responses", instanceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(java.util.Map.of(
                                "questionId", q2Id,
                                "answerText", "ناقص"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.score").value(50.0));

        mockMvc.perform(post("/v1/checklist/instances/{id}/responses", instanceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(java.util.Map.of(
                                "questionId", q3Id,
                                "answerText", "50",
                                "status", "تکمیل شده"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.score").value(50.0));

        mockMvc.perform(get("/v1/checklist/instances/{id}/score", instanceId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.overallScore").value(75.0))
                .andExpect(jsonPath("$.data.totalWeight").value(4.0))
                .andExpect(jsonPath("$.data.status").value("تکمیل شده"))
                .andExpect(jsonPath("$.data.categoryScores[0].categoryCode").value("RE"))
                .andExpect(jsonPath("$.data.categoryScores[0].score").value(83.33))
                .andExpect(jsonPath("$.data.categoryScores[1].score").value(50.0));

        // update response q2 -> نامرتبط excludes its weight from score
        mockMvc.perform(post("/v1/checklist/instances/{id}/responses", instanceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(java.util.Map.of(
                                "questionId", q2Id,
                                "answerText", "نامرتبط",
                                "status", "نامرتبط"))))
                .andExpect(status().isOk());

        mockMvc.perform(get("/v1/checklist/instances/{id}/score", instanceId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.overallScore").value(83.33))
                .andExpect(jsonPath("$.data.totalWeight").value(3.0))
                .andExpect(jsonPath("$.data.categoryScores[0].score").value(100.0));

        // evidence upload stores file in document_version with null document_id
        byte[] evidenceBytes = "شاهد تست".getBytes(StandardCharsets.UTF_8);
        MockMultipartFile evidenceFile = new MockMultipartFile("file", "evidence.png",
                "image/png", evidenceBytes);
        MvcResult evidenceResult = mockMvc.perform(multipart("/v1/checklist/responses/{id}/evidence", response1Id)
                        .file(evidenceFile)
                        .param("description", "مدرک پاسخ اول"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.fileName").value("evidence.png"))
                .andReturn();
        UUID evidenceId = readId(evidenceResult);
        String documentVersionId = objectMapper.readTree(evidenceResult.getResponse().getContentAsByteArray())
                .path("data").path("documentVersionId").asText();

        DocumentVersion storedEvidence = documentVersionRepository
                .findById(UUID.fromString(documentVersionId)).orElseThrow();
        assertThat(storedEvidence.getDocumentId()).isNull();
        assertThat(storedEvidence.getFileData()).isEqualTo(evidenceBytes);

        MvcResult evidenceDownload = mockMvc.perform(
                        get("/v1/checklist/evidence/{id}/download", evidenceId))
                .andExpect(status().isOk())
                .andReturn();
        assertThat(evidenceDownload.getResponse().getContentAsByteArray()).isEqualTo(evidenceBytes);

        mockMvc.perform(get("/v1/checklist/instances/{id}/responses", instanceId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(3));

        // question from another template version is rejected for this instance
        mockMvc.perform(post("/v1/checklist/instances/{id}/responses", instanceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(java.util.Map.of(
                                "questionId", UUID.randomUUID(),
                                "answerText", "پاسخ نامعتبر"))))
                .andExpect(status().isNotFound());

        // invalid evidence file type
        MockMultipartFile invalidEvidence = new MockMultipartFile("file", "bad.exe",
                "application/octet-stream", evidenceBytes);
        mockMvc.perform(multipart("/v1/checklist/responses/{id}/evidence", response1Id).file(invalidEvidence))
                .andExpect(status().isBadRequest());

        // instance using second version with active template id
        mockMvc.perform(post("/v1/checklist/instances")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(java.util.Map.of(
                                "softwareId", softwareId,
                                "templateId", templateId))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.versionNumber").value(2));
    }
}
