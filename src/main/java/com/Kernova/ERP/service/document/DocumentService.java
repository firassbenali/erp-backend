package com.Kernova.ERP.service.document;

import com.Kernova.ERP.domain.model.Document;
import com.Kernova.ERP.domain.repository.DocumentRepository;
import com.Kernova.ERP.service.notification.NotificationService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final NotificationService notificationService;
    private final Path storageLocation;

    public DocumentService(DocumentRepository documentRepository,
                           NotificationService notificationService,
                           @Value("${app.upload.dir:uploads}") String uploadDir) {
        this.documentRepository = documentRepository;
        this.notificationService = notificationService;
        this.storageLocation = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            java.nio.file.Files.createDirectories(this.storageLocation);
        } catch (Exception ex) {
            throw new RuntimeException("Could not create upload storage directory", ex);
        }
    }

    @Transactional
    public Document uploadDocument(Long clientId, Long uploadedBy, String title, String category, String description, String version, MultipartFile file) {
        try {
            String originalFileName = file.getOriginalFilename();
            String fileExtension = "";
            if (originalFileName != null && originalFileName.contains(".")) {
                fileExtension = originalFileName.substring(originalFileName.lastIndexOf("."));
            }
            String storedFileName = UUID.randomUUID().toString() + fileExtension;
            Path targetLocation = this.storageLocation.resolve(storedFileName);
            java.nio.file.Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

            Document document = new Document();
            document.setClientId(clientId);
            document.setUploadedBy(uploadedBy);
            document.setTitle(title != null && !title.isBlank() ? title : originalFileName);
            document.setCategory(category != null ? category : "GENERAL");
            document.setFileName(originalFileName);
            document.setFilePath(targetLocation.toString());
            document.setFileType(file.getContentType());
            document.setVersion(version != null ? version : "1.0");
            document.setDescription(description);
            document.setUploadedAt(LocalDateTime.now());

            Document saved = documentRepository.save(document);

            // Auto notification trigger
            notificationService.createNotification(
                    uploadedBy,
                    clientId,
                    "Nouveau document ajouté",
                    "Le document '" + saved.getTitle() + "' a été ajouté sous la catégorie " + saved.getCategory(),
                    "DOCUMENT"
            );

            return saved;
        } catch (IOException ex) {
            throw new RuntimeException("Could not store file " + file.getOriginalFilename(), ex);
        }
    }

    public List<Document> getDocuments(Long clientId, String category) {
        if (clientId != null && category != null) {
            return documentRepository.findByClientIdAndCategory(clientId, category);
        } else if (clientId != null) {
            return documentRepository.findByClientId(clientId);
        } else if (category != null) {
            return documentRepository.findByCategory(category);
        }
        return documentRepository.findAll();
    }

    public Document getDocumentById(Long id) {
        Document document = documentRepository.findById(id);
        if (document == null) {
            throw new IllegalArgumentException("Document not found with id: " + id);
        }
        return document;
    }

    public Resource loadFileAsResource(Long documentId) {
        Document document = getDocumentById(documentId);
        try {
            Path filePath = Paths.get(document.getFilePath()).normalize();
            Resource resource = new UrlResource(filePath.toUri());
            if (resource.exists()) {
                return resource;
            } else {
                throw new RuntimeException("File not found on disk: " + document.getFileName());
            }
        } catch (MalformedURLException ex) {
            throw new RuntimeException("File path invalid", ex);
        }
    }

    @Transactional
    public void deleteDocument(Long id) {
        Document document = getDocumentById(id);
        try {
            Path filePath = Paths.get(document.getFilePath()).normalize();
            java.nio.file.Files.deleteIfExists(filePath);
        } catch (IOException ignored) {}
        documentRepository.deleteById(id);
    }
}
