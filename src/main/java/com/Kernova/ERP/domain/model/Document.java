package com.Kernova.ERP.domain.model;

import java.time.LocalDateTime;

public class Document {
    private Long idDocument;
    private Long clientId;
    private Long uploadedBy;
    private String title;
    private String category;
    private String fileName;
    private String filePath;
    private String fileType;
    private String version;
    private String description;
    private LocalDateTime uploadedAt;

    public Document() {}

    public Document(Long idDocument, Long clientId, Long uploadedBy, String title, String category, String fileName, String filePath, String fileType, String version, String description, LocalDateTime uploadedAt) {
        this.idDocument = idDocument;
        this.clientId = clientId;
        this.uploadedBy = uploadedBy;
        this.title = title;
        this.category = category;
        this.fileName = fileName;
        this.filePath = filePath;
        this.fileType = fileType;
        this.version = version;
        this.description = description;
        this.uploadedAt = uploadedAt;
    }

    public Long getIdDocument() { return idDocument; }
    public void setIdDocument(Long idDocument) { this.idDocument = idDocument; }

    public Long getClientId() { return clientId; }
    public void setClientId(Long clientId) { this.clientId = clientId; }

    public Long getUploadedBy() { return uploadedBy; }
    public void setUploadedBy(Long uploadedBy) { this.uploadedBy = uploadedBy; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public String getFileType() { return fileType; }
    public void setFileType(String fileType) { this.fileType = fileType; }

    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDateTime getUploadedAt() { return uploadedAt; }
    public void setUploadedAt(LocalDateTime uploadedAt) { this.uploadedAt = uploadedAt; }
}
