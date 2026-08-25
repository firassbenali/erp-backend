package com.Kernova.ERP.service.document;

import com.Kernova.ERP.domain.model.Document;
import com.Kernova.ERP.domain.repository.DocumentRepository;
import com.Kernova.ERP.service.notification.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.Resource;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("DocumentService — Unit Tests")
class DocumentServiceTest {

    @Mock
    private DocumentRepository documentRepository;

    @Mock
    private NotificationService notificationService;

    @TempDir
    Path tempDir;

    private DocumentService documentService;

    private Document sampleDocument;

    @BeforeEach
    void setUp() {
        documentService = new DocumentService(documentRepository, notificationService, tempDir.toString());

        sampleDocument = new Document();
        sampleDocument.setIdDocument(1L);
        sampleDocument.setClientId(10L);
        sampleDocument.setUploadedBy(1L);
        sampleDocument.setTitle("Cahier des charges");
        sampleDocument.setCategory("CONTRACT");
        sampleDocument.setFileName("cahier_des_charges.pdf");
        sampleDocument.setFilePath(tempDir.resolve("cahier_des_charges.pdf").toString());
        sampleDocument.setFileType("application/pdf");
        sampleDocument.setVersion("1.0");
    }

    @Test
    @DisplayName("uploadDocument — doit sauvegarder le fichier sur disque et créer la notification")
    void uploadDocument_shouldSaveFileAndNotify() throws IOException {
        MockMultipartFile file = new MockMultipartFile(
                "file", "test.pdf", "application/pdf", "Contenu de test PDF".getBytes()
        );

        when(documentRepository.save(any(Document.class))).thenAnswer(inv -> {
            Document doc = inv.getArgument(0);
            doc.setIdDocument(100L);
            return doc;
        });

        Document result = documentService.uploadDocument(
                10L, 1L, "Test Document", "CONTRACT", "Description test", "1.0", file
        );

        assertThat(result.getTitle()).isEqualTo("Test Document");
        assertThat(result.getCategory()).isEqualTo("CONTRACT");
        assertThat(result.getFileName()).isEqualTo("test.pdf");
        assertThat(result.getFilePath()).isNotBlank();
        assertThat(Files.exists(Path.of(result.getFilePath()))).isTrue();

        verify(notificationService).createNotification(
                eq(1L), eq(10L), eq("Nouveau document ajouté"), anyString(), eq("DOCUMENT")
        );
    }

    @Test
    @DisplayName("getDocuments — doit filtrer par clientId et category")
    void getDocuments_shouldFilterByClientAndCategory() {
        when(documentRepository.findByClientIdAndCategory(10L, "CONTRACT")).thenReturn(List.of(sampleDocument));

        List<Document> result = documentService.getDocuments(10L, "CONTRACT");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("Cahier des charges");
    }

    @Test
    @DisplayName("getDocuments — doit filtrer par clientId uniquement")
    void getDocuments_shouldFilterByClientOnly() {
        when(documentRepository.findByClientId(10L)).thenReturn(List.of(sampleDocument));

        List<Document> result = documentService.getDocuments(10L, null);

        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("getDocuments — doit filtrer par category uniquement")
    void getDocuments_shouldFilterByCategoryOnly() {
        when(documentRepository.findByCategory("CONTRACT")).thenReturn(List.of(sampleDocument));

        List<Document> result = documentService.getDocuments(null, "CONTRACT");

        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("getDocuments — doit tout retourner si aucun filtre fourni")
    void getDocuments_shouldReturnAllIfNoFilter() {
        when(documentRepository.findAll()).thenReturn(List.of(sampleDocument));

        List<Document> result = documentService.getDocuments(null, null);

        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("getDocumentById — doit lever une exception si inexistant")
    void getDocumentById_shouldThrowIfNotFound() {
        when(documentRepository.findById(99L)).thenReturn(null);

        assertThatThrownBy(() -> documentService.getDocumentById(99L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("loadFileAsResource — doit charger le fichier sous forme de ressource si présent")
    void loadFileAsResource_shouldReturnResource() throws IOException {
        Path filePath = tempDir.resolve("test-file.txt");
        Files.writeString(filePath, "Hello World");

        sampleDocument.setFilePath(filePath.toString());
        sampleDocument.setFileName("test-file.txt");

        when(documentRepository.findById(1L)).thenReturn(sampleDocument);

        Resource resource = documentService.loadFileAsResource(1L);

        assertThat(resource).isNotNull();
        assertThat(resource.exists()).isTrue();
    }

    @Test
    @DisplayName("deleteDocument — doit supprimer le fichier du disque et l'entrée de la base")
    void deleteDocument_shouldDeleteFileAndDatabaseRecord() throws IOException {
        Path filePath = tempDir.resolve("to-delete.txt");
        Files.writeString(filePath, "To be deleted");
        sampleDocument.setFilePath(filePath.toString());

        when(documentRepository.findById(1L)).thenReturn(sampleDocument);

        documentService.deleteDocument(1L);

        assertThat(Files.exists(filePath)).isFalse();
        verify(documentRepository).deleteById(1L);
    }
}
