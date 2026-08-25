package com.Kernova.ERP.web.mapper;

import com.Kernova.ERP.domain.model.Project;
import com.Kernova.ERP.domain.model.ProjectDocument;
import com.Kernova.ERP.domain.model.Notification;
import com.Kernova.ERP.persistance.entity.ProjectEntity;
import com.Kernova.ERP.persistance.entity.ProjectDocumentEntity;
import com.Kernova.ERP.persistance.entity.NotificationEntity;
import com.Kernova.ERP.web.dto.ProjectDto;
import com.Kernova.ERP.web.dto.ProjectDocumentDto;
import com.Kernova.ERP.web.dto.NotificationDto;
import org.springframework.stereotype.Component;

@Component
public class ProjectMapper {

    // Project Mappings
    public Project toDomain(ProjectEntity entity) {
        if (entity == null) return null;
        Project domain = new Project();
        domain.setId(entity.getId());
        domain.setClientId(entity.getClientId());
        domain.setContractId(entity.getContractId());
        domain.setName(entity.getName());
        domain.setDescription(entity.getDescription());
        domain.setBudget(entity.getBudget());
        domain.setPriority(entity.getPriority());
        domain.setStatus(entity.getStatus());
        domain.setCurrentPhase(entity.getCurrentPhase());
        domain.setProgress(entity.getProgress());
        domain.setStartDate(entity.getStartDate());
        domain.setEndDate(entity.getEndDate());
        return domain;
    }

    public ProjectEntity toEntity(Project domain) {
        if (domain == null) return null;
        ProjectEntity entity = new ProjectEntity();
        entity.setId(domain.getId());
        entity.setClientId(domain.getClientId());
        entity.setContractId(domain.getContractId());
        entity.setName(domain.getName());
        entity.setDescription(domain.getDescription());
        entity.setBudget(domain.getBudget());
        entity.setPriority(domain.getPriority());
        entity.setStatus(domain.getStatus());
        entity.setCurrentPhase(domain.getCurrentPhase());
        entity.setProgress(domain.getProgress());
        entity.setStartDate(domain.getStartDate());
        entity.setEndDate(domain.getEndDate());
        return entity;
    }

    public ProjectDto toDto(Project domain) {
        if (domain == null) return null;
        ProjectDto dto = new ProjectDto();
        dto.setId(domain.getId());
        dto.setClientId(domain.getClientId());
        dto.setContractId(domain.getContractId());
        dto.setName(domain.getName());
        dto.setDescription(domain.getDescription());
        dto.setBudget(domain.getBudget());
        dto.setPriority(domain.getPriority());
        dto.setStatus(domain.getStatus());
        dto.setCurrentPhase(domain.getCurrentPhase());
        dto.setProgress(domain.getProgress());
        dto.setStartDate(domain.getStartDate());
        dto.setEndDate(domain.getEndDate());
        return dto;
    }

    public Project toDomainFromDto(ProjectDto dto) {
        if (dto == null) return null;
        Project domain = new Project();
        domain.setId(dto.getId());
        domain.setClientId(dto.getClientId());
        domain.setContractId(dto.getContractId());
        domain.setName(dto.getName());
        domain.setDescription(dto.getDescription());
        domain.setBudget(dto.getBudget());
        domain.setPriority(dto.getPriority());
        domain.setStatus(dto.getStatus());
        domain.setCurrentPhase(dto.getCurrentPhase());
        domain.setProgress(dto.getProgress());
        domain.setStartDate(dto.getStartDate());
        domain.setEndDate(dto.getEndDate());
        return domain;
    }

    // ProjectDocument Mappings
    public ProjectDocument toDomain(ProjectDocumentEntity entity) {
        if (entity == null) return null;
        ProjectDocument domain = new ProjectDocument();
        domain.setId(entity.getId());
        domain.setProjectId(entity.getProjectId());
        domain.setTitle(entity.getTitle());
        domain.setCategory(entity.getCategory());
        domain.setVersion(entity.getVersion());
        domain.setFilePath(entity.getFilePath());
        domain.setUploadedBy(entity.getUploadedBy());
        domain.setUploadedAt(entity.getUploadedAt());
        return domain;
    }

    public ProjectDocumentEntity toEntity(ProjectDocument domain) {
        if (domain == null) return null;
        ProjectDocumentEntity entity = new ProjectDocumentEntity();
        entity.setId(domain.getId());
        entity.setProjectId(domain.getProjectId());
        entity.setTitle(domain.getTitle());
        entity.setCategory(domain.getCategory());
        entity.setVersion(domain.getVersion());
        entity.setFilePath(domain.getFilePath());
        entity.setUploadedBy(domain.getUploadedBy());
        entity.setUploadedAt(domain.getUploadedAt());
        return entity;
    }

    public ProjectDocumentDto toDto(ProjectDocument domain) {
        if (domain == null) return null;
        ProjectDocumentDto dto = new ProjectDocumentDto();
        dto.setId(domain.getId());
        dto.setProjectId(domain.getProjectId());
        dto.setTitle(domain.getTitle());
        dto.setCategory(domain.getCategory());
        dto.setVersion(domain.getVersion());
        dto.setFilePath(domain.getFilePath());
        dto.setUploadedBy(domain.getUploadedBy());
        dto.setUploadedAt(domain.getUploadedAt());
        return dto;
    }

    public ProjectDocument toDomainFromDto(ProjectDocumentDto dto) {
        if (dto == null) return null;
        ProjectDocument domain = new ProjectDocument();
        domain.setId(dto.getId());
        domain.setProjectId(dto.getProjectId());
        domain.setTitle(dto.getTitle());
        domain.setCategory(dto.getCategory());
        domain.setVersion(dto.getVersion());
        domain.setFilePath(dto.getFilePath());
        domain.setUploadedBy(dto.getUploadedBy());
        domain.setUploadedAt(dto.getUploadedAt());
        return domain;
    }

}
