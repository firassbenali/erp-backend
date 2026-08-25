package com.Kernova.ERP.web.mapper;

import com.Kernova.ERP.domain.model.Document;
import com.Kernova.ERP.web.dto.DocumentDto;
import org.springframework.stereotype.Component;

@Component
public class DocumentMapper {

    public DocumentDto toDto(Document domain) {
        if (domain == null) return null;
        return DocumentDto.builder()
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

    public Document toDomain(DocumentDto dto) {
        if (dto == null) return null;
        return new Document(
                dto.getIdDocument(),
                dto.getClientId(),
                dto.getUploadedBy(),
                dto.getTitle(),
                dto.getCategory(),
                dto.getFileName(),
                dto.getFilePath(),
                dto.getFileType(),
                dto.getVersion(),
                dto.getDescription(),
                dto.getUploadedAt()
        );
    }
}
