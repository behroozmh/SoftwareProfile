package com.org.software;

import com.fasterxml.jackson.databind.JsonNode;
import com.org.software.support.ApiTestSupport;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;
import java.util.UUID;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class TechnologyAndInfrastructureIntegrationTest extends ApiTestSupport {

    @Test
    void technologyCatalogCrudAndSoftwareAssignment() throws Exception {
        MvcResult created = mockMvc.perform(post("/v1/technology/catalog")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Spring Boot",
                                "category", "framework",
                                "recommendedVersion", "3.4.3",
                                "supportStatus", "supported",
                                "endOfSupportDate", "2028-12-31"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.name").value("Spring Boot"))
                .andReturn();
        UUID techId = readId(created);

        mockMvc.perform(post("/v1/technology/catalog")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "spring boot",
                                "category", "FRAMEWORK"))))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/v1/technology/catalog")
                        .param("category", "framework")
                        .param("name", "spring"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].id", hasItem(techId.toString())));

        mockMvc.perform(get("/v1/technology/catalog/{id}", techId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.recommendedVersion").value("3.4.3"));

        mockMvc.perform(put("/v1/technology/catalog/{id}", techId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Spring Boot",
                                "category", "framework",
                                "recommendedVersion", "3.5.0",
                                "supportStatus", "supported"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.recommendedVersion").value("3.5.0"));

        UUID softwareId = createSoftware("سامانه فناوری");
        mockMvc.perform(post("/v1/software/{id}/technologies", softwareId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "technologyId", techId,
                                "versionUsed", "3.4.3",
                                "usageDescription", "فریم‌ورک اصلی",
                                "targetUpgradeVersion", "3.5.0"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.technologyName").value("Spring Boot"));

        mockMvc.perform(get("/v1/software/{id}/technologies", softwareId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].versionUsed").value("3.4.3"));

        mockMvc.perform(delete("/v1/technology/catalog/{id}", techId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/v1/technology/catalog/{id}", techId))
                .andExpect(status().isNotFound());
    }

    @Test
    void environmentServerDatabaseAndApiWork() throws Exception {
        UUID softwareId = createSoftware("سامانه زیرساخت");

        MvcResult environmentResult = mockMvc.perform(post("/v1/infrastructure/environments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "softwareId", softwareId,
                                "environmentName", "تولید",
                                "environmentType", "PRODUCTION",
                                "deploymentMethod", "Docker",
                                "serviceStatus", "فعال",
                                "description", "محیط تولید"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.environmentName").value("تولید"))
                .andReturn();
        UUID environmentId = readId(environmentResult);

        mockMvc.perform(post("/v1/infrastructure/environments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "softwareId", softwareId,
                                "environmentName", "تولید"))))
                .andExpect(status().isConflict());

        MvcResult serverResult = mockMvc.perform(post("/v1/infrastructure/servers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "hostname", "app-prod-01",
                                "ipAddress", "10.0.0.10",
                                "cpu", "8 vCPU",
                                "ram", "16GB",
                                "storage", "200GB",
                                "operatingSystem", "Ubuntu 22.04",
                                "port", 443,
                                "domain", "app.example.ir"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.hostname").value("app-prod-01"))
                .andReturn();
        UUID serverId = readId(serverResult);

        mockMvc.perform(post("/v1/infrastructure/environments/{envId}/servers", environmentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "serverId", serverId,
                                "roleInEnvironment", "application"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.serverId").value(serverId.toString()));

        mockMvc.perform(post("/v1/infrastructure/databases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "softwareId", softwareId,
                                "dbName", "portfolio_prod",
                                "dbType", "PostgreSQL",
                                "dbVersion", "17",
                                "serverId", serverId))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.dbName").value("portfolio_prod"));

        mockMvc.perform(post("/v1/infrastructure/apis")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "softwareId", softwareId,
                                "apiName", "Portfolio API",
                                "direction", "OUT",
                                "protocol", "REST",
                                "endpoint", "https://api.example.ir/v1",
                                "description", "API اصلی"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.apiName").value("Portfolio API"));

        mockMvc.perform(get("/v1/infrastructure/{softwareId}", softwareId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.environments.length()").value(1))
                .andExpect(jsonPath("$.data.environments[0].servers[0].hostname").value("app-prod-01"))
                .andExpect(jsonPath("$.data.environments[0].servers[0].roleInEnvironment").value("application"))
                .andExpect(jsonPath("$.data.servers.length()").value(1))
                .andExpect(jsonPath("$.data.databases[0].dbName").value("portfolio_prod"))
                .andExpect(jsonPath("$.data.apis[0].apiName").value("Portfolio API"));
    }
}
