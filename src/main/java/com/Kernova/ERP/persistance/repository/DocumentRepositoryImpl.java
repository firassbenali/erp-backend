package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.domain.model.Document;
import com.Kernova.ERP.domain.repository.DocumentRepository;
import com.Kernova.ERP.persistance.entity.DocumentEntity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class DocumentRepositoryImpl implements DocumentRepository {

    private final JpaDocumentRepository jpaDocumentRepository;

    public DocumentRepositoryImpl(JpaDocumentRepository jpaDocumentRepository) {
        this.jpaDocumentRepository = jpaDocumentRepository;
    }

    @Override
    public Document save(Document document) {
        DocumentEntity entity = toEntity(document);
        DocumentEntity saved = jpaDocumentRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public List<Document> findAll() {
        return jpaDocumentRepository.findAll().stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public Document findById(Long id) {
        return jpaDocumentRepository.findById(id).map(this::toDomain).orElse(null);
    }

    @Override
    public List<Document> findByClientId(Long clientId) {
        return jpaDocumentRepository.findByClientId(clientId).stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<Document> findByCategory(String category) {
        return jpaDocumentRepository.findByCategory(category).stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<Document> findByClientIdAndCategory(Long clientId, String category) {
        return jpaDocumentRepository.findByClientIdAndCategory(clientId, category).stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public void deleteById(Long id) {
        jpaDocumentRepository.deleteById(id);
    }

    private DocumentEntity toEntity(Document domain) {
        if (domain == null) return null;
        return DocumentEntity.builder()
                .idDocument(domain.getIdDocument())
                .clientId(domain.getClientId())
                .uploadedBy(domain.getUploadedBy())
                .title(domain.getTitle())
                .category(domain.getCategory())
                .fileName(domain.getFileName())
                .filePath(domain.getFilePath())
                .fileType(domain.getFileType())
                .version(domain.getVersion())
                .description(domain.getDescription())
                .uploadedAt(domain.getUploadedAt())
                .build();
    }

    private Document toDomain(DocumentEntity entity) {
        if (entity == null) return null;
        return new Document(
                entity.getIdDocument(),
                entity.getClientId(),
                entity.getUploadedBy(),
                entity.getTitle(),
                entity.getCategory(),
                entity.getFileName(),
                entity.getFilePath(),
                entity.getFileType(),
                entity.getVersion(),
                entity.getDescription(),
                entity.getUploadedAt()
        );
    }
}
