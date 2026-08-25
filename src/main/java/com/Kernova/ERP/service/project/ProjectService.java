package com.Kernova.ERP.service.project;

import com.Kernova.ERP.domain.model.Project;
import com.Kernova.ERP.domain.model.ProjectDocument;
import com.Kernova.ERP.domain.model.Notification;
import com.Kernova.ERP.domain.repository.ProjectRepository;
import com.Kernova.ERP.domain.repository.ProjectDocumentRepository;
import com.Kernova.ERP.domain.repository.NotificationRepository;
import com.Kernova.ERP.web.dto.ReportDtos;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final ProjectDocumentRepository documentRepository;
    private final NotificationRepository notificationRepository;

    private static final String UPLOAD_DIR = "uploads/projects";

    public ProjectService(ProjectRepository projectRepository,
                          ProjectDocumentRepository documentRepository,
                          NotificationRepository notificationRepository) {
        this.projectRepository = projectRepository;
        this.documentRepository = documentRepository;
        this.notificationRepository = notificationRepository;
    }

    // ==========================================
    // 2.1 Project Management (CRUD)
    // ==========================================
    public Project createProject(Project project) {
        if (project.getStatus() == null) {
            project.setStatus("PLANNED");
        }
        if (project.getCurrentPhase() == null) {
            project.setCurrentPhase("INITIATION");
        }
        if (project.getProgress() == null) {
            project.setProgress(0);
        }
        return projectRepository.save(project);
    }

    public Project updateProject(Long id, Project updated) {
        Project existing = getProjectById(id);
        existing.setName(updated.getName());
        existing.setDescription(updated.getDescription());
        existing.setClientId(updated.getClientId());
        existing.setContractId(updated.getContractId());
        existing.setPriority(updated.getPriority());
        existing.setStartDate(updated.getStartDate());
        existing.setEndDate(updated.getEndDate());
        if (updated.getBudget() != null) {
            existing.setBudget(updated.getBudget());
        }
        return projectRepository.save(existing);
    }

    public Project getProjectById(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Project not found with ID: " + id));
    }

    public List<Project> getAllProjects() {
        return projectRepository.findAll();
    }

    public void deleteProject(Long id) {
        // Ensure project exists
        getProjectById(id);
        
        // Delete all project documents metadata
        List<ProjectDocument> docs = documentRepository.findByProjectId(id);
        for (ProjectDocument doc : docs) {
            try {
                Path path = Paths.get(doc.getFilePath());
                Files.deleteIfExists(path);
            } catch (Exception ignored) {}
            documentRepository.deleteById(doc.getId());
        }

        projectRepository.deleteById(id);
    }

    public List<Project> searchProjects(String name, String status, String currentPhase, String priority) {
        return projectRepository.searchAndFilter(name, status, currentPhase, priority);
    }

    // ==========================================
    // 2.2 Project Lifecycle
    // ==========================================
    public Project updateStatus(Long id, String status) {
        Project existing = getProjectById(id);
        existing.setStatus(status.toUpperCase());
        return projectRepository.save(existing);
    }

    public Project updatePhase(Long id, String phase) {
        Project existing = getProjectById(id);
        existing.setCurrentPhase(phase.toUpperCase());
        return projectRepository.save(existing);
    }

    public Project updateProgress(Long id, Integer progress) {
        if (progress < 0 || progress > 100) {
            throw new IllegalArgumentException("Progress must be between 0 and 100%");
        }
        Project existing = getProjectById(id);
        existing.setProgress(progress);
        if (progress == 100) {
            existing.setStatus("COMPLETED");
            existing.setCurrentPhase("CLOSURE");
        }
        return projectRepository.save(existing);
    }

    // ==========================================
    // 2.3 Budget Management
    // ==========================================
    public Project defineBudget(Long id, BigDecimal budget) {
        Project existing = getProjectById(id);
        existing.setBudget(budget);
        return projectRepository.save(existing);
    }

    public ReportDtos.BudgetStats getBudgetStats() {
        List<Project> projects = projectRepository.findAll();
        BigDecimal total = BigDecimal.ZERO;
        BigDecimal max = BigDecimal.ZERO;
        BigDecimal min = null;
        int count = 0;

        for (Project p : projects) {
            if (p.getBudget() != null) {
                BigDecimal budget = p.getBudget();
                total = total.add(budget);
                if (budget.compareTo(max) > 0) {
                    max = budget;
                }
                if (min == null || budget.compareTo(min) < 0) {
                    min = budget;
                }
                count++;
            }
        }

        if (min == null) {
            min = BigDecimal.ZERO;
        }

        BigDecimal average = count == 0 ? BigDecimal.ZERO : total.divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP);

        return new ReportDtos.BudgetStats(total, average, max, min, projects.size());
    }

    // ==========================================
    // 2.4 Documentation
    // ==========================================
    public ProjectDocument uploadDocument(Long projectId, String title, String category, String version,
                                          byte[] fileBytes, String originalFileName, Long uploadedBy) throws IOException {
        // Verify project exists
        getProjectById(projectId);

        Path uploadPath = Paths.get(UPLOAD_DIR);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        String fileName = System.currentTimeMillis() + "_" + originalFileName;
        Path filePath = uploadPath.resolve(fileName);
        Files.write(filePath, fileBytes);

        ProjectDocument doc = new ProjectDocument();
        doc.setProjectId(projectId);
        doc.setTitle(title);
        doc.setCategory(category);
        doc.setVersion(version != null ? version : "1.0.0");
        doc.setFilePath(filePath.toString());
        doc.setUploadedBy(uploadedBy);
        doc.setUploadedAt(LocalDateTime.now());

        return documentRepository.save(doc);
    }

    public ProjectDocument getDocumentById(Long docId) {
        return documentRepository.findById(docId)
                .orElseThrow(() -> new IllegalArgumentException("Document not found with ID: " + docId));
    }

    public List<ProjectDocument> getDocumentsByProject(Long projectId) {
        // Verify project exists
        getProjectById(projectId);
        return documentRepository.findByProjectId(projectId);
    }

    public void deleteDocument(Long docId) {
        ProjectDocument doc = getDocumentById(docId);
        try {
            Path path = Paths.get(doc.getFilePath());
            Files.deleteIfExists(path);
        } catch (Exception ignored) {}
        documentRepository.deleteById(docId);
    }

    public ProjectDocument manageDocumentVersion(Long docId, String newVersion, byte[] fileBytes,
                                                 String originalFileName, Long uploadedBy) throws IOException {
        ProjectDocument existingDoc = getDocumentById(docId);

        // Delete old file on disk
        try {
            Path oldPath = Paths.get(existingDoc.getFilePath());
            Files.deleteIfExists(oldPath);
        } catch (Exception ignored) {}

        // Write new file
        Path uploadPath = Paths.get(UPLOAD_DIR);
        String fileName = System.currentTimeMillis() + "_" + originalFileName;
        Path filePath = uploadPath.resolve(fileName);
        Files.write(filePath, fileBytes);

        existingDoc.setVersion(newVersion);
        existingDoc.setFilePath(filePath.toString());
        existingDoc.setUploadedBy(uploadedBy);
        existingDoc.setUploadedAt(LocalDateTime.now());

        return documentRepository.save(existingDoc);
    }

    // ==========================================
    // 2.5 Deadlines & Delay Notifications
    // ==========================================
    public Project setDeadline(Long id, LocalDate endDate) {
        Project existing = getProjectById(id);
        existing.setEndDate(endDate);
        return projectRepository.save(existing);
    }

    public List<Notification> checkAndNotifyDelayedProjects() {
        List<Project> allProjects = projectRepository.findAll();
        LocalDate today = LocalDate.now();

        return allProjects.stream()
                .filter(p -> p.getEndDate() != null 
                        && p.getEndDate().isBefore(today) 
                        && !"COMPLETED".equals(p.getStatus()))
                .map(p -> {
                    Notification notification = new Notification();
                    notification.setClientId(p.getClientId());
                    notification.setUserId(1L); // Default Admin User
                    notification.setTitle("Project Deadline Exceeded: " + p.getName());
                    notification.setMessage(String.format("The project '%s' has exceeded its deadline of %s. Current status: %s.",
                            p.getName(), p.getEndDate(), p.getStatus()));
                    notification.setType("DELAY_ALERT");
                    notification.setRead(false);
                    notification.setCreatedAt(LocalDateTime.now());
                    
                    // Mark project status as delayed internally if it wasn't already
                    if (!"DELAYED".equals(p.getStatus())) {
                        p.setStatus("DELAYED");
                        projectRepository.save(p);
                    }
                    
                    return notificationRepository.save(notification);
                })
                .collect(Collectors.toList());
    }

    public List<Notification> getDelayNotifications() {
        return notificationRepository.findAll().stream()
                .filter(n -> "DELAY_ALERT".equals(n.getType()))
                .collect(Collectors.toList());
    }

    // ==========================================
    // 2.6 Reports
    // ==========================================
    public ReportDtos.ProjectSummary getProjectSummary(Long id) {
        Project p = getProjectById(id);
        LocalDate start = p.getStartDate();
        LocalDate end = p.getEndDate();
        LocalDate today = LocalDate.now();

        long totalDays = 0;
        long daysRemaining = 0;
        boolean isDelayed = false;

        if (start != null && end != null) {
            totalDays = ChronoUnit.DAYS.between(start, end);
            if (end.isBefore(today)) {
                daysRemaining = 0;
                isDelayed = !"COMPLETED".equals(p.getStatus());
            } else {
                daysRemaining = ChronoUnit.DAYS.between(today, end);
            }
        }

        return new ReportDtos.ProjectSummary(
                p.getId(),
                p.getName(),
                p.getDescription(),
                p.getBudget(),
                p.getStatus(),
                p.getCurrentPhase(),
                p.getProgress(),
                totalDays,
                daysRemaining,
                isDelayed
        );
    }

    public List<ReportDtos.ProgressReportItem> getProgressReport() {
        return projectRepository.findAll().stream()
                .map(p -> new ReportDtos.ProgressReportItem(
                        p.getId(),
                        p.getName(),
                        p.getStatus(),
                        p.getCurrentPhase(),
                        p.getProgress()
                ))
                .collect(Collectors.toList());
    }

    public ReportDtos.BudgetReport getBudgetReport() {
        List<ReportDtos.BudgetReportItem> items = projectRepository.findAll().stream()
                .map(p -> new ReportDtos.BudgetReportItem(
                        p.getId(),
                        p.getName(),
                        p.getBudget() != null ? p.getBudget() : BigDecimal.ZERO,
                        p.getStatus()
                ))
                .collect(Collectors.toList());

        ReportDtos.BudgetStats stats = getBudgetStats();
        return new ReportDtos.BudgetReport(items, stats);
    }
}
