package com.Kernova.ERP.web.dto.response;

import com.Kernova.ERP.service.resourceplanning.ResourcePlanningService;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class ResourcePlanningDashboardStatsResponse {

    private long totalEmployees;
    private long availableEmployees;
    private long fullyAllocatedEmployees;
    private long overallocatedEmployees;
    private long underutilizedEmployees;
    private int activeProjects;
    private double averageWorkload;
    private Map<String, Double> workloadByDepartment;
    private Map<String, Integer> allocationByProject;
    private Map<String, Long> utilizationDistribution;
    private List<WorkloadTrendPointResponse> workloadTrend;
    private List<EmployeeAllocationInfoResponse> fullyAllocatedEmployeesList;
    private List<EmployeeAllocationInfoResponse> underutilizedEmployeesList;

    public ResourcePlanningDashboardStatsResponse(ResourcePlanningService.ResourcePlanningDashboardStats stats) {
        this.totalEmployees = stats.totalEmployees();
        this.availableEmployees = stats.availableEmployees();
        this.fullyAllocatedEmployees = stats.fullyAllocatedEmployees();
        this.overallocatedEmployees = stats.overallocatedEmployees();
        this.underutilizedEmployees = stats.underutilizedEmployees();
        this.activeProjects = stats.activeProjects();
        this.averageWorkload = stats.averageWorkload();
        this.workloadByDepartment = stats.workloadByDepartment();
        this.allocationByProject = stats.allocationByProject();
        this.utilizationDistribution = stats.utilizationDistribution();
        this.workloadTrend = stats.workloadTrend().stream()
                .map(WorkloadTrendPointResponse::new)
                .toList();
        this.fullyAllocatedEmployeesList = stats.fullyAllocatedEmployeesList().stream()
                .map(EmployeeAllocationInfoResponse::new)
                .toList();
        this.underutilizedEmployeesList = stats.underutilizedEmployeesList().stream()
                .map(EmployeeAllocationInfoResponse::new)
                .toList();
    }

    // Getters
    public long getTotalEmployees() { return totalEmployees; }
    public long getAvailableEmployees() { return availableEmployees; }
    public long getFullyAllocatedEmployees() { return fullyAllocatedEmployees; }
    public long getOverallocatedEmployees() { return overallocatedEmployees; }
    public long getUnderutilizedEmployees() { return underutilizedEmployees; }
    public int getActiveProjects() { return activeProjects; }
    public double getAverageWorkload() { return averageWorkload; }
    public Map<String, Double> getWorkloadByDepartment() { return workloadByDepartment; }
    public Map<String, Integer> getAllocationByProject() { return allocationByProject; }
    public Map<String, Long> getUtilizationDistribution() { return utilizationDistribution; }
    public List<WorkloadTrendPointResponse> getWorkloadTrend() { return workloadTrend; }
    public List<EmployeeAllocationInfoResponse> getFullyAllocatedEmployeesList() { return fullyAllocatedEmployeesList; }
    public List<EmployeeAllocationInfoResponse> getUnderutilizedEmployeesList() { return underutilizedEmployeesList; }

    public static class WorkloadTrendPointResponse {
        private String period;
        private double averageWorkload;

        public WorkloadTrendPointResponse(ResourcePlanningService.WorkloadTrendPoint point) {
            this.period = point.period();
            this.averageWorkload = point.averageWorkload();
        }

        public String getPeriod() { return period; }
        public double getAverageWorkload() { return averageWorkload; }
    }

    public static class EmployeeAllocationInfoResponse {
        private Long employeeId;
        private String employeeName;
        private int allocationPercentage;

        public EmployeeAllocationInfoResponse(ResourcePlanningService.EmployeeAllocationInfo info) {
            this.employeeId = info.employeeId();
            this.employeeName = info.employeeName();
            this.allocationPercentage = info.allocationPercentage();
        }

        public Long getEmployeeId() { return employeeId; }
        public String getEmployeeName() { return employeeName; }
        public int getAllocationPercentage() { return allocationPercentage; }
    }
}