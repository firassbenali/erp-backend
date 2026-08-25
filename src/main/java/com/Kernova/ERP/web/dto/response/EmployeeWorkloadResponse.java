package com.Kernova.ERP.web.dto.response;

import com.Kernova.ERP.service.resourceplanning.ResourcePlanningService;
import java.time.LocalDate;
import java.util.List;

public class EmployeeWorkloadResponse {

    private Long employeeId;
    private String employeeName;
    private String department;
    private String position;
    private String availability;
    private List<ProjectAllocationSummaryResponse> currentProjects;
    private List<TaskSummaryResponse> currentTasks;
    private int totalAllocation;
    private String workloadStatus;
    private long assignedTasks;
    private long activeTasks;
    private long overdueTasks;
    private long completedTasks;

    public EmployeeWorkloadResponse(ResourcePlanningService.EmployeeWorkload workload) {
        this.employeeId = workload.employeeId();
        this.employeeName = workload.employeeName();
        this.department = workload.department();
        this.position = workload.position();
        this.availability = workload.availability();
        this.currentProjects = workload.currentProjects().stream()
                .map(ProjectAllocationSummaryResponse::new)
                .toList();
        this.currentTasks = workload.currentTasks().stream()
                .map(TaskSummaryResponse::new)
                .toList();
        this.totalAllocation = workload.totalAllocation();
        this.workloadStatus = workload.workloadStatus().name();
        this.assignedTasks = workload.assignedTasks();
        this.activeTasks = workload.activeTasks();
        this.overdueTasks = workload.overdueTasks();
        this.completedTasks = workload.completedTasks();
    }

    // Getters
    public Long getEmployeeId() { return employeeId; }
    public String getEmployeeName() { return employeeName; }
    public String getDepartment() { return department; }
    public String getPosition() { return position; }
    public String getAvailability() { return availability; }
    public List<ProjectAllocationSummaryResponse> getCurrentProjects() { return currentProjects; }
    public List<TaskSummaryResponse> getCurrentTasks() { return currentTasks; }
    public int getTotalAllocation() { return totalAllocation; }
    public String getWorkloadStatus() { return workloadStatus; }
    public long getAssignedTasks() { return assignedTasks; }
    public long getActiveTasks() { return activeTasks; }
    public long getOverdueTasks() { return overdueTasks; }
    public long getCompletedTasks() { return completedTasks; }

    public static class ProjectAllocationSummaryResponse {
        private Long projectId;
        private String projectName;
        private int allocationPercentage;
        private LocalDate startDate;
        private LocalDate endDate;
        private String role;

        public ProjectAllocationSummaryResponse(ResourcePlanningService.ProjectAllocationSummary summary) {
            this.projectId = summary.projectId();
            this.projectName = summary.projectName();
            this.allocationPercentage = summary.allocationPercentage();
            this.startDate = summary.startDate();
            this.endDate = summary.endDate();
            this.role = summary.role();
        }

        public Long getProjectId() { return projectId; }
        public String getProjectName() { return projectName; }
        public int getAllocationPercentage() { return allocationPercentage; }
        public LocalDate getStartDate() { return startDate; }
        public LocalDate getEndDate() { return endDate; }
        public String getRole() { return role; }
    }

    public static class TaskSummaryResponse {
        private Long taskId;
        private String title;
        private String projectName;
        private String priority;
        private String status;
        private LocalDate deadline;

        public TaskSummaryResponse(ResourcePlanningService.TaskSummary summary) {
            this.taskId = summary.taskId();
            this.title = summary.title();
            this.projectName = summary.projectName();
            this.priority = summary.priority();
            this.status = summary.status();
            this.deadline = summary.deadline();
        }

        public Long getTaskId() { return taskId; }
        public String getTitle() { return title; }
        public String getProjectName() { return projectName; }
        public String getPriority() { return priority; }
        public String getStatus() { return status; }
        public LocalDate getDeadline() { return deadline; }
    }
}