package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.persistance.entity.ProjectEntity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class JpaProjectRepositoryTest {

    @Autowired
    private JpaProjectRepository jpaProjectRepository;

    @Test
    @DisplayName("Save project entity to database and retrieve by ID")
    void testSaveAndFindById() {
        ProjectEntity project = new ProjectEntity();
        project.setName("ERP Platform Migration");
        project.setDescription("Migration of legacy ERP to Spring Boot");
        project.setBudget(new BigDecimal("25000.00"));
        project.setStatus("PLANNED");
        project.setCurrentPhase("INITIATION");
        project.setProgress(0);
        project.setStartDate(LocalDate.of(2026, 1, 1));
        project.setEndDate(LocalDate.of(2026, 12, 31));

        ProjectEntity saved = jpaProjectRepository.save(project);

        assertThat(saved.getId()).isNotNull();

        Optional<ProjectEntity> found = jpaProjectRepository.findById(saved.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("ERP Platform Migration");
        assertThat(found.get().getBudget()).isEqualByComparingTo("25000.00");
    }

    @Test
    @DisplayName("Search and filter projects using dynamic query parameters")
    void testSearchAndFilter() {
        ProjectEntity p1 = new ProjectEntity();
        p1.setName("Web Redesign Project");
        p1.setStatus("IN_PROGRESS");
        p1.setCurrentPhase("EXECUTION");
        p1.setPriority("HIGH");
        jpaProjectRepository.save(p1);

        ProjectEntity p2 = new ProjectEntity();
        p2.setName("Mobile App Development");
        p2.setStatus("PLANNED");
        p2.setCurrentPhase("INITIATION");
        p2.setPriority("MEDIUM");
        jpaProjectRepository.save(p2);

        // Filter by name substring (case-insensitive)
        List<ProjectEntity> searchResult = jpaProjectRepository.searchAndFilter("Redesign", null, null, null);
        assertThat(searchResult).hasSize(1);
        assertThat(searchResult.get(0).getName()).isEqualTo("Web Redesign Project");

        // Filter by status and priority
        List<ProjectEntity> statusResult = jpaProjectRepository.searchAndFilter(null, "IN_PROGRESS", null, "HIGH");
        assertThat(statusResult).hasSize(1);
        assertThat(statusResult.get(0).getPriority()).isEqualTo("HIGH");
    }

    @Test
    @DisplayName("Delete project by ID")
    void testDeleteById() {
        ProjectEntity project = new ProjectEntity();
        project.setName("Temporary Project");
        project.setStatus("CANCELLED");
        ProjectEntity saved = jpaProjectRepository.save(project);

        jpaProjectRepository.deleteById(saved.getId());

        Optional<ProjectEntity> found = jpaProjectRepository.findById(saved.getId());
        assertThat(found).isEmpty();
    }
}
