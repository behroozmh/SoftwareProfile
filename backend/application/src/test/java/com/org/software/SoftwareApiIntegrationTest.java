package com.org.software;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.org.software.support.ApiTestSupport;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SoftwareApiIntegrationTest extends ApiTestSupport {

    @Autowired
    private ObjectMapper mapper;

    @Test
    void createSoftwareGeneratesUniqueCodeAndAudit() throws Exception {
        MvcResult first = mockMvc.perform(post("/v1/software")
                        .header("X-Dev-User", "test-admin")
                        .header("X-Dev-Roles", "ADMIN")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "nameFa", "سامانه اول",
                                "nameEn", "First System",
                                "ownerUnit", "واحد توسعه"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.code", matchesPattern("SW-\\d{6}")))
                .andExpect(jsonPath("$.data.isActive").value(true))
                .andExpect(jsonPath("$.data.lifecycleStatus").value("پیشنهادی"))
                .andExpect(jsonPath("$.data.createdBy").value("test-admin"))
                .andReturn();

        UUID id = readId(first);
        String code1 = mapper.readTree(first.getResponse().getContentAsByteArray())
                .path("data").path("code").asText();

        MvcResult second = mockMvc.perform(post("/v1/software")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("nameFa", "سامانه دوم"))))
                .andExpect(status().isCreated())
                .andReturn();
        String code2 = mapper.readTree(second.getResponse().getContentAsByteArray())
                .path("data").path("code").asText();
        assertThat(code2).isNotEqualTo(code1);

        mockMvc.perform(get("/v1/software/{id}/audit", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].entityType").value("Software"))
                .andExpect(jsonPath("$.data[0].action").value("INSERT"))
                .andExpect(jsonPath("$.data[0].newValues.code").value(code1));
    }

    @Test
    void listFilterUpdateVersionAndSoftDeleteWork() throws Exception {
        UUID id = createSoftware("سامانه مدیریت اسناد");

        mockMvc.perform(get("/v1/software")
                        .param("name", "اسناد")
                        .param("page", "0")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pagination.page").value(0))
                .andExpect(jsonPath("$.pagination.size").value(5))
                .andExpect(jsonPath("$.data[*].id", hasItem(id.toString())));

        mockMvc.perform(put("/v1/software/{id}", id)
                        .header("X-Dev-User", "test-admin")
                        .header("X-Dev-Roles", "ADMIN")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "nameFa", "سامانه مدیریت اسناد (ویرایش‌شده)",
                                "lifecycleStatus", "در حال توسعه",
                                "ownerUnit", "واحد اسناد"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.nameFa").value("سامانه مدیریت اسناد (ویرایش‌شده)"))
                .andExpect(jsonPath("$.data.lifecycleStatus").value("در حال توسعه"))
                .andExpect(jsonPath("$.data.version").value(2));

        mockMvc.perform(post("/v1/software/{id}/versions", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "versionNumber", "1.0.0",
                                "releaseDate", "2026-12-22",
                                "changesSummary", "نسخه اولیه",
                                "lifecycleStatus", "در حال توسعه"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.versionNumber").value("1.0.0"));

        mockMvc.perform(post("/v1/software/{id}/versions", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("versionNumber", "1.0.0"))))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/v1/software/{id}/versions", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(greaterThanOrEqualTo(1)));

        mockMvc.perform(delete("/v1/software/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/v1/software/{id}", id))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/v1/software/{id}/audit", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].action", hasItem("UPDATE")))
                .andExpect(jsonPath("$.data[*].action", hasItem("DELETE")));
    }

    @Test
    void validationAndRbacEnforced() throws Exception {
        mockMvc.perform(post("/v1/software")
                        .header("X-Dev-Roles", "VIEWER")
                        .header("X-Dev-User", "reader")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("nameFa", "بدون دسترسی"))))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/v1/software")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("nameEn", "missing farsi name"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errors[0]", containsString("nameFa")));

        UUID id = createSoftware("سامانه امن");

        mockMvc.perform(get("/v1/software/{id}", id)
                        .header("X-Dev-User", "reader")
                        .header("X-Dev-Roles", "VIEWER"))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/v1/software/{id}", id)
                        .header("X-Dev-User", "reader")
                        .header("X-Dev-Roles", "VIEWER"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/v1/software")
                        .header("X-Dev-User", "owner")
                        .header("X-Dev-Roles", "SOFTWARE_OWNER")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("nameFa", "سامانه مالک"))))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/v1/software")
                        .header("X-Dev-User", "reader")
                        .header("X-Dev-Roles", "VIEWER"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Frame-Options", "DENY"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().string("Content-Security-Policy", "default-src 'self'"));
    }

    @Test
    void invalidLifecycleStatusRejected() throws Exception {
        mockMvc.perform(post("/v1/software")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "nameFa", "سامانه نامعتبر",
                                "lifecycleStatus", "وضعیت ناشناخته"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void identityAndAccessEndpointsWork() throws Exception {
        mockMvc.perform(get("/v1/users/me")
                        .header("X-Dev-User", "alice")
                        .header("X-Dev-Roles", "ANALYST,VIEWER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.username").value("alice"))
                .andExpect(jsonPath("$.data.roles", hasItem("ANALYST")));

        mockMvc.perform(get("/v1/users/me")
                        .header("X-Dev-User", "viewer")
                        .header("X-Dev-Roles", "VIEWER"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/v1/users")
                        .header("X-Dev-Roles", "VIEWER"))
                .andExpect(status().isForbidden());

        MvcResult usersResult = mockMvc.perform(get("/v1/users")
                        .header("X-Dev-Roles", "ADMIN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].username", hasItem("alice")))
                .andReturn();
        JsonNode users = mapper.readTree(usersResult.getResponse().getContentAsByteArray()).path("data");
        UUID aliceId = null;
        for (JsonNode user : users) {
            if ("alice".equals(user.path("username").asText())) {
                aliceId = UUID.fromString(user.path("id").asText());
            }
        }
        assertThat(aliceId).isNotNull();

        mockMvc.perform(get("/v1/roles").header("X-Dev-Roles", "ADMIN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].code", hasItem("ADMIN")))
                .andExpect(jsonPath("$.data[*].code", hasItem("VIEWER")));

        mockMvc.perform(post("/v1/roles")
                        .header("X-Dev-Roles", "ADMIN")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "code", "auditor",
                                "nameFa", "ممیز",
                                "description", "نقش تستی"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.code").value("AUDITOR"));

        mockMvc.perform(post("/v1/roles")
                        .header("X-Dev-Roles", "ADMIN")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "code", "AUDITOR",
                                "nameFa", "تکراری"))))
                .andExpect(status().isConflict());

        UUID softwareId = createSoftware("سامانه دسترسی");
        String grants = mapper.writeValueAsString(Map.of("grants", java.util.List.of(
                Map.of("userId", aliceId, "accessLevel", "write"))));
        mockMvc.perform(put("/v1/software/{id}/access", softwareId)
                        .header("X-Dev-Roles", "SOFTWARE_OWNER")
                        .header("X-Dev-User", "owner")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(grants))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].username").value("alice"))
                .andExpect(jsonPath("$.data[0].accessLevel").value("WRITE"));

        mockMvc.perform(post("/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("username", "bob"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.username").value("bob"))
                .andExpect(jsonPath("$.data.roles", hasItem("VIEWER")));

        mockMvc.perform(post("/v1/auth/logout"))
                .andExpect(status().isOk());
    }

    @Test
    void openApiDocumentationIsAvailable() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openapi").exists())
                .andExpect(jsonPath("$.info.title").value("Software Portfolio Backend API"))
                .andExpect(jsonPath("$.paths['/v1/software']").exists())
                .andExpect(jsonPath("$.paths['/v1/checklist/templates']").exists())
                .andExpect(jsonPath("$.paths['/v1/analysis/{softwareId}']").exists());
    }
}
