package com.Kernova.ERP.web.dto.response;

import com.Kernova.ERP.service.resourceplanning.ResourcePlanningService;
import java.time.LocalDate;
import java.util.List;

public class ProjectAllocationResponse {

    private Long projectId;
    private String projectName;
    private String projectStatus;
    private LocalDate projectStartDate;
    private LocalDate projectEndDate;
    private List<EmployeeAllocationSummaryResponse> allocations;
    private int totalAllocation;
    private int taskCount;

    public ProjectAllocationResponse(ResourcePlanningService.ProjectAllocation allocation) {
        this.projectId = allocation.projectId();
        this.projectName = allocation.projectName();
        this.projectStatus = allocation.projectStatus();
        this.projectStartDate = allocation.projectStartDate();
        this.projectEndDate = allocation.projectEndDate();
        this.allocations = allocation.allocations().stream()
                .map(EmployeeAllocationSummaryResponse::new)
                .toList();
        this.totalAllocation = allocation.totalAllocation();
        this.taskCount = allocation.taskCount();
    }

    // Getters
    public Long getProjectId() { return projectId; }
    public String getProjectName() { return projectName; }
    public String getProjectStatus() { return projectStatus; }
    public LocalDate getProjectStartDate() { return projectStartDate; }
    public LocalDate getProjectEndDate() { return projectEndDate; }
    public List<EmployeeAllocationSummaryResponse> getAllocations() { return allocations; }
    public int getTotalAllocation() { return totalAllocation; }
    public int getTaskCount() { return taskCount; }

    public static class EmployeeAllocationSummaryResponse {
        private Long employeeId;
        private String employeeName;
        private String department;
        private int allocationPercentage;
        private LocalDate startDate;
        private LocalDate endDate;
        private String role;

        public EmployeeAllocationSummaryResponse(ResourcePlanningService.EmployeeAllocationSummary summary) {
            this.employeeId = summary.employeeId();
            this.employeeName = summary.employeeName();
            this.department = summary.department();
            this.allocationPercentage = summary.allocationPercentage();
            this.startDate = summary.startDate();
            this.endDate = summary.endDate();
            this.role = summary.role();
        }

        public Long getEmployeeId() { return employeeId; }
        public String getEmployeeName() { return employeeName; }
        public String getDepartment() { return department; }
        public int getAllocationPercentage() { return allocationPercentage; }
        public LocalDate getStartDate() { return startDate; }
        public LocalDate getEndDate() { return endDate; }
        public String getRole() { return role; }
    }
}