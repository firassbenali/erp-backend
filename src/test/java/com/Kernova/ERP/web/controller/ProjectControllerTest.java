package com.Kernova.ERP.web.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ProjectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("POST /api/projects creates project and returns HTTP 201 Created")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testCreateProjectApi() throws Exception {
        String json = """
            {
                "name": "ERP Integration Test",
                "description": "Full end-to-end API verification",
                "budget": 45000.00,
                "priority": "HIGH"
            }
            """;

        mockMvc.perform(post("/api/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("ERP Integration Test"))
                .andExpect(jsonPath("$.status").value("PLANNED"))
                .andExpect(jsonPath("$.progress").value(0));
    }

    @Test
    @DisplayName("GET /api/projects retrieves all created projects")
    @WithMockUser(username = "user", roles = {"USER"})
    void testGetAllProjectsApi() throws Exception {
        String createJson = """
            {
                "name": "Frontend Redesign",
                "budget": 12000.00
            }
            """;

        mockMvc.perform(post("/api/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].name").exists());
    }

    @Test
    @DisplayName("PATCH /api/projects/{id}/progress updates progress via HTTP")
    @WithMockUser(username = "manager", roles = {"MANAGER"})
    void testUpdateProgressApi() throws Exception {
        String createJson = """
            {
                "name": "AI Module Development",
                "description": "Implement AI features",
                "budget": 60000.00,
                "priority": "HIGH"
            }
            """;

        MvcResult createResult = mockMvc.perform(post("/api/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isCreated())
                .andReturn();

        String responseContent = createResult.getResponse().getContentAsString();
        long id = objectMapper.readTree(responseContent).get("id").asLong();

        // Update to 50%
        mockMvc.perform(patch("/api/projects/" + id + "/progress")
                        .param("progress", "50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.progress").value(50));

        // Update to 100% - should be COMPLETED
        mockMvc.perform(patch("/api/projects/" + id + "/progress")
                        .param("progress", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.progress").value(100))
                .andExpect(jsonPath("$.status").value("COMPLETED"));
    }

    @Test
    @DisplayName("GET /api/projects/reports/budget returns budget report and statistics")
    @WithMockUser(username = "finance", roles = {"FINANCE"})
    void testGetBudgetReportApi() throws Exception {
        mockMvc.perform(get("/api/projects/reports/budget"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items").isArray())
                .andExpect(jsonPath("$.stats").exists());
    }

    @Test
    @DisplayName("Unauthorized access should return 403 Forbidden")
    @WithMockUser(username = "guest", roles = {"GUEST"})
    void testUnauthorizedAccess_shouldReturn403() throws Exception {
        String json = """
            {
                "name": "Should Fail",
                "description": "This should be blocked",
                "budget": 1000.00,
                "priority": "HIGH"
            }
            """;

        // Guest trying to create project (requires ADMIN)
        mockMvc.perform(post("/api/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Create project with invalid data should return 400 Bad Request")
    @WithMockUser(roles = {"ADMIN"})
    void testCreateProject_withInvalidData_shouldReturn400() throws Exception {
        // Missing required fields
        String invalidJson = """
            {
                "description": "Missing name field",
                "budget": 1000.00
            }
            """;

        mockMvc.perform(post("/api/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }
}