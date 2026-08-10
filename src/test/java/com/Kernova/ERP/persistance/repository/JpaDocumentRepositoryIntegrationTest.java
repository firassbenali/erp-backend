package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.persistance.entity.DocumentEntity;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@TestPropertySource(locations = "classpath:application-test.properties")
@DisplayName("JpaDocumentRepository — Integration Tests (PostgreSQL)")
class JpaDocumentRepositoryIntegrationTest {

    @Autowired
    private JpaDocumentRepository documentRepository;

    private DocumentEntity savedDocument;

    @BeforeEach
    void setUp() {
        DocumentEntity entity = DocumentEntity.builder()
                .clientId(10L)
                .uploadedBy(1L)
                .title("Spécifications Techniques")
                .category("TECHNICAL")
                .fileName("specs_v1.pdf")
                .filePath("/uploads/specs_v1.pdf")
                .fileType("application/pdf")
                .version("1.0")
                .uploadedAt(LocalDateTime.now())
                .build();
        savedDocument = documentRepository.save(entity);
    }

    @AfterEach
    void tearDown() {
        documentRepository.deleteAll();
    }

    @Test
    @DisplayName("save & findById — doit persister le document")
    void saveAndFindById_shouldPersistDocument() {
        assertThat(savedDocument.getIdDocument()).isNotNull().isPositive();
        assertThat(documentRepository.findById(savedDocument.getIdDocument())).isPresent();
    }

    @Test
    @DisplayName("findByClientId — doit filtrer par clientId")
    void findByClientId_shouldReturnDocuments() {
        List<DocumentEntity> list = documentRepository.findByClientId(10L);
        assertThat(list).hasSize(1);
    }

    @Test
    @DisplayName("findByCategory — doit filtrer par category")
    void findByCategory_shouldReturnDocuments() {
        List<DocumentEntity> list = documentRepository.findByCategory("TECHNICAL");
        assertThat(list).hasSize(1);
    }

    @Test
    @DisplayName("findByClientIdAndCategory — doit filtrer par clientId et category")
    void findByClientIdAndCategory_shouldReturnDocuments() {
        List<DocumentEntity> list = documentRepository.findByClientIdAndCategory(10L, "TECHNICAL");
        assertThat(list).hasSize(1);
    }
}
