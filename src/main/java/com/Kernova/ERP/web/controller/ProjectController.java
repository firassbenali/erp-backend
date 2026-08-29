package com.Kernova.ERP.web.controller;

import com.Kernova.ERP.domain.model.Project;
import com.Kernova.ERP.domain.model.ProjectDocument;
import com.Kernova.ERP.domain.model.Notification;
import com.Kernova.ERP.service.project.ProjectService;
import com.Kernova.ERP.web.dto.ProjectDto;
import com.Kernova.ERP.web.dto.ProjectDocumentDto;
import com.Kernova.ERP.web.dto.NotificationDto;
import com.Kernova.ERP.web.dto.ReportDtos;
import com.Kernova.ERP.web.mapper.ProjectMapper;
import com.Kernova.ERP.web.mapper.NotificationMapper;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projectService;
    private final ProjectMapper projectMapper;
    private final NotificationMapper notificationMapper;

    public ProjectController(ProjectService projectService, ProjectMapper projectMapper, NotificationMapper notificationMapper) {
        this.projectService = projectService;
        this.projectMapper = projectMapper;
        this.notificationMapper = notificationMapper;
    }

    // ==========================================
    // 2.1 Project Management (CRUD)
    // ==========================================
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MANAGER', 'PROJECT_MANAGER', 'FINANCE')")
    public ResponseEntity<?> createProject(@Valid @RequestBody ProjectDto dto, BindingResult bindingResult) {

        // Check for validation errors
        if (bindingResult.hasErrors()) {
            Map<String, String> errors = new HashMap<>();
            for (FieldError error : bindingResult.getFieldErrors()) {
                errors.put(error.getField(), error.getDefaultMessage());
            }
            return ResponseEntity.badRequest().body(errors);
        }

        Project domain = projectMapper.toDomainFromDto(dto);
        Project created = projectService.createProject(domain);
        return ResponseEntity.status(HttpStatus.CREATED).body(projectMapper.toDto(created));
    }

    @GetMapping
    public ResponseEntity<List<ProjectDto>> getProjects(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String currentPhase,
            @RequestParam(required = false) String priority) {

        List<Project> projects;
        if (name != null || status != null || currentPhase != null || priority != null) {
            projects = projectService.searchProjects(name, status, currentPhase, priority);
        } else {
            projects = projectService.getAllProjects();
        }

        List<ProjectDto> response = projects.stream()
                .map(projectMapper::toDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProjectDto> getProjectById(@PathVariable Long id) {
        Project project = projectService.getProjectById(id);
        return ResponseEntity.ok(projectMapper.toDto(project));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateProject(@PathVariable Long id, @Valid @RequestBody ProjectDto dto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            Map<String, String> errors = new HashMap<>();
            for (FieldError error : bindingResult.getFieldErrors()) {
                errors.put(error.getField(), error.getDefaultMessage());
            }
            return ResponseEntity.badRequest().body(errors);
        }

        Project domain = projectMapper.toDomainFromDto(dto);
        Project updated = projectService.updateProject(id, domain);
        return ResponseEntity.ok(projectMapper.toDto(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProject(@PathVariable Long id) {
        projectService.deleteProject(id);
        return ResponseEntity.noContent().build();
    }

    // ==========================================
    // 2.2 Project Lifecycle
    // ==========================================
    @PatchMapping("/{id}/status")
    public ResponseEntity<ProjectDto> updateStatus(@PathVariable Long id, @RequestParam String status) {
        Project updated = projectService.updateStatus(id, status);
        return ResponseEntity.ok(projectMapper.toDto(updated));
    }

    @PatchMapping("/{id}/phase")
    public ResponseEntity<ProjectDto> updatePhase(@PathVariable Long id, @RequestParam String phase) {
        Project updated = projectService.updatePhase(id, phase);
        return ResponseEntity.ok(projectMapper.toDto(updated));
    }

    @PatchMapping("/{id}/progress")
    public ResponseEntity<ProjectDto> updateProgress(@PathVariable Long id, @RequestParam Integer progress) {
        Project updated = projectService.updateProgress(id, progress);
        return ResponseEntity.ok(projectMapper.toDto(updated));
    }

    // ==========================================
    // 2.3 Budget Management
    // ==========================================
    @PatchMapping("/{id}/budget")
    public ResponseEntity<ProjectDto> updateBudget(@PathVariable Long id, @RequestParam BigDecimal budget) {
        Project updated = projectService.defineBudget(id, budget);
        return ResponseEntity.ok(projectMapper.toDto(updated));
    }

    // ==========================================
    // 2.4 Documentation
    // ==========================================
    @PostMapping(value = "/{id}/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProjectDocumentDto> uploadDocument(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file,
            @RequestParam("title") String title,
            @RequestParam("category") String category,
            @RequestParam(value = "version", required = false) String version,
            @RequestParam(value = "uploadedBy", defaultValue = "1") Long uploadedBy) throws IOException {

        if (file.isEmpty()) {
            throw new IllegalArgumentException("Cannot upload an empty file");
        }

        ProjectDocument doc = projectService.uploadDocument(
                id, title, category, version, file.getBytes(), file.getOriginalFilename(), uploadedBy);

        return ResponseEntity.status(HttpStatus.CREATED).body(projectMapper.toDto(doc));
    }

    @GetMapping("/{id}/documents")
    public ResponseEntity<List<ProjectDocumentDto>> getDocuments(@PathVariable Long id) {
        List<ProjectDocumentDto> docs = projectService.getDocumentsByProject(id).stream()
                .map(projectMapper::toDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(docs);
    }

    @GetMapping("/documents/{docId}/download")
    public ResponseEntity<Resource> downloadDocument(@PathVariable Long docId) {
        ProjectDocument doc = projectService.getDocumentById(docId);
        Path path = Paths.get(doc.getFilePath());

        try {
            Resource resource = new UrlResource(path.toUri());
            if (resource.exists() || resource.isReadable()) {
                return ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_OCTET_STREAM)
                        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                        .body(resource);
            } else {
                throw new IllegalArgumentException("Could not read document file at path: " + doc.getFilePath());
            }
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("Invalid file URI syntax: " + e.getMessage());
        }
    }

    @DeleteMapping("/documents/{docId}")
    public ResponseEntity<Void> deleteDocument(@PathVariable Long docId) {
        projectService.deleteDocument(docId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping(value = "/documents/{docId}/version", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProjectDocumentDto> updateDocumentVersion(
            @PathVariable Long docId,
            @RequestParam("file") MultipartFile file,
            @RequestParam("version") String version,
            @RequestParam(value = "uploadedBy", defaultValue = "1") Long uploadedBy) throws IOException {

        if (file.isEmpty()) {
            throw new IllegalArgumentException("Cannot upload an empty file");
        }

        ProjectDocument updated = projectService.manageDocumentVersion(
                docId, version, file.getBytes(), file.getOriginalFilename(), uploadedBy);

        return ResponseEntity.ok(projectMapper.toDto(updated));
    }

    // ==========================================
    // 2.5 Deadlines & Delay Notifications
    // ==========================================
    @PatchMapping("/{id}/deadline")
    public ResponseEntity<ProjectDto> updateDeadline(@PathVariable Long id, @RequestParam String endDate) {
        LocalDate date = LocalDate.parse(endDate);
        Project updated = projectService.setDeadline(id, date);
        return ResponseEntity.ok(projectMapper.toDto(updated));
    }

    @PostMapping("/check-delays")
    public ResponseEntity<List<NotificationDto>> checkDelays() {
        List<NotificationDto> notifications = projectService.checkAndNotifyDelayedProjects().stream()
                .map(notificationMapper::toDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(notifications);
    }

    @GetMapping("/notifications")
    public ResponseEntity<List<NotificationDto>> getNotifications() {
        List<NotificationDto> notifications = projectService.getDelayNotifications().stream()
                .map(notificationMapper::toDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(notifications);
    }

    // ==========================================
    // 2.6 Reports
    // ==========================================
    @GetMapping("/{id}/summary")
    public ResponseEntity<ReportDtos.ProjectSummary> getProjectSummary(@PathVariable Long id) {
        ReportDtos.ProjectSummary summary = projectService.getProjectSummary(id);
        return ResponseEntity.ok(summary);
    }

    @GetMapping("/reports/progress")
    public ResponseEntity<List<ReportDtos.ProgressReportItem>> getProgressReport() {
        List<ReportDtos.ProgressReportItem> report = projectService.getProgressReport();
        return ResponseEntity.ok(report);
    }

    @GetMapping("/reports/budget")
    public ResponseEntity<ReportDtos.BudgetReport> getBudgetReport() {
        ReportDtos.BudgetReport report = projectService.getBudgetReport();
        return ResponseEntity.ok(report);
    }
}