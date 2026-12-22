package com.org.software.support;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public abstract class ApiTestSupport {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    protected UUID createSoftware(String nameFa) throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
                "nameFa", nameFa,
                "nameEn", "Test Software",
                "ownerUnit", "واحد فناوری اطلاعات",
                "description", "شناسنامه تستی",
                "importanceLevel", "HIGH",
                "sensitivityLevel", "MEDIUM",
                "businessGroup", "فناوری"
        ));
        MvcResult result = mockMvc.perform(post("/v1/software")
                        .header("X-Dev-User", "test-admin")
                        .header("X-Dev-Roles", "ADMIN")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();
        return readId(result);
    }

    protected UUID readId(MvcResult result) throws Exception {
        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsByteArray());
        return UUID.fromString(root.path("data").path("id").asText());
    }
}
