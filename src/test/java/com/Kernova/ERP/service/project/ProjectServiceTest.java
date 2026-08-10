package com.Kernova.ERP.service.project;

import com.Kernova.ERP.domain.model.Project;
import com.Kernova.ERP.domain.model.ProjectDocument;
import com.Kernova.ERP.web.dto.ReportDtos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class ProjectServiceTest {

    @Autowired
    private ProjectService projectService;

    @Test
    @DisplayName("Create project sets default status (PLANNED), phase (INITIATION), and progress (0)")
    void testCreateProjectDefaults() {
        Project project = new Project();
        project.setName("Cloud Architecture Setup");
        project.setBudget(new BigDecimal("18000.00"));

        Project created = projectService.createProject(project);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getStatus()).isEqualTo("PLANNED");
        assertThat(created.getCurrentPhase()).isEqualTo("INITIATION");
        assertThat(created.getProgress()).isEqualTo(0);
    }

    @Test
    @DisplayName("Updating project progress to 100% automatically sets status to COMPLETED and phase to CLOSURE")
    void testProgressAutoCompletion() {
        Project project = new Project();
        project.setName("Security Audit");
        Project created = projectService.createProject(project);

        Project updated = projectService.updateProgress(created.getId(), 100);

        assertThat(updated.getProgress()).isEqualTo(100);
        assertThat(updated.getStatus()).isEqualTo("COMPLETED");
        assertThat(updated.getCurrentPhase()).isEqualTo("CLOSURE");
    }

    @Test
    @DisplayName("Progress updates outside 0-100% range throw IllegalArgumentException")
    void testInvalidProgressValidation() {
        Project project = new Project();
        project.setName("Data Warehouse Build");
        Project created = projectService.createProject(project);

        assertThatThrownBy(() -> projectService.updateProgress(created.getId(), 150))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Progress must be between 0 and 100%");
    }

    @Test
    @DisplayName("Budget stats calculation aggregates total, average, max, and min budgets")
    void testBudgetStatsCalculation() {
        Project p1 = new Project();
        p1.setName("Project One");
        p1.setBudget(new BigDecimal("10000.00"));
        projectService.createProject(p1);

        Project p2 = new Project();
        p2.setName("Project Two");
        p2.setBudget(new BigDecimal("30000.00"));
        projectService.createProject(p2);

        ReportDtos.BudgetStats stats = projectService.getBudgetStats();

        assertThat(stats.getTotalBudget()).isEqualByComparingTo("40000.00");
        assertThat(stats.getAverageBudget()).isEqualByComparingTo("20000.00");
        assertThat(stats.getMaxBudget()).isEqualByComparingTo("30000.00");
        assertThat(stats.getMinBudget()).isEqualByComparingTo("10000.00");
    }

    @Test
    @DisplayName("Upload document saves metadata and returns document entity")
    void testUploadDocument() throws IOException {
        Project project = new Project();
        project.setName("Documentation Test Project");
        Project createdProject = projectService.createProject(project);

        byte[] content = "Project Specification Document Content".getBytes();
        ProjectDocument doc = projectService.uploadDocument(
                createdProject.getId(),
                "Architecture Specification",
                "Technical",
                "1.0.0",
                content,
                "spec.pdf",
                1L
        );

        assertThat(doc.getId()).isNotNull();
        assertThat(doc.getProjectId()).isEqualTo(createdProject.getId());
        assertThat(doc.getTitle()).isEqualTo("Architecture Specification");

        List<ProjectDocument> docs = projectService.getDocumentsByProject(createdProject.getId());
        assertThat(docs).hasSize(1);
    }
}
