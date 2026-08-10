package com.Kernova.ERP.web.dto;

import java.time.LocalDateTime;

public class ProjectDocumentDto {

    private Long id;
    private Long projectId;
    private String title;
    private String category;
    private String version;
    private String filePath;
    private Long uploadedBy;
    private LocalDateTime uploadedAt;

    public ProjectDocumentDto() {}

    public ProjectDocumentDto(Long id, Long projectId, String title, String category, String version, String filePath, Long uploadedBy, LocalDateTime uploadedAt) {
        this.id = id;
        this.projectId = projectId;
        this.title = title;
        this.category = category;
        this.version = version;
        this.filePath = filePath;
        this.uploadedBy = uploadedBy;
        this.uploadedAt = uploadedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public Long getUploadedBy() {
        return uploadedBy;
    }

    public void setUploadedBy(Long uploadedBy) {
        this.uploadedBy = uploadedBy;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }

    public void setUploadedAt(LocalDateTime uploadedAt) {
        this.uploadedAt = uploadedAt;
    }
}
