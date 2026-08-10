package com.Kernova.ERP.web.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ProjectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("POST /api/projects creates project and returns HTTP 201 Created")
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
                .andExpect(jsonPath("$.currentPhase").value("INITIATION"))
                .andExpect(jsonPath("$.progress").value(0));
    }

    @Test
    @DisplayName("GET /api/projects retrieves all created projects")
    void testGetAllProjectsApi() throws Exception {
        String json = """
            {
                "name": "Frontend Redesign",
                "budget": 12000.00
            }
            """;

        mockMvc.perform(post("/api/projects")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].name").exists());
    }

    @Test
    @DisplayName("PATCH /api/projects/{id}/progress updates progress via HTTP")
    void testUpdateProgressApi() throws Exception {
        String json = """
            {
                "name": "AI Module Development",
                "budget": 60000.00
            }
            """;

        String response = mockMvc.perform(post("/api/projects")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        // Extract ID from JSON response simply
        long id = Long.parseLong(response.replaceAll(".*\"id\":(\\d+).*", "$1"));

        mockMvc.perform(patch("/api/projects/" + id + "/progress")
                .param("progress", "50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.progress").value(50));
    }

    @Test
    @DisplayName("GET /api/projects/reports/budget returns budget report and statistics")
    void testGetBudgetReportApi() throws Exception {
        mockMvc.perform(get("/api/projects/reports/budget"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items").isArray())
                .andExpect(jsonPath("$.stats").exists());
    }
}
