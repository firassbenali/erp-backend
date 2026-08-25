package com.Kernova.ERP.service.resourceplanning;

import com.Kernova.ERP.domain.model.Employee;
import com.Kernova.ERP.domain.model.Project;
import com.Kernova.ERP.domain.model.ResourceAllocation;
import com.Kernova.ERP.domain.model.Task;
import com.Kernova.ERP.domain.repository.EmployeeRepository;
import com.Kernova.ERP.domain.repository.ProjectRepository;
import com.Kernova.ERP.domain.repository.ResourceAllocationRepository;
import com.Kernova.ERP.domain.repository.TaskRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ResourcePlanningService {

    private static final String ROLE_ADMIN = "ROLE_ADMIN";
    private static final String ROLE_HR = "ROLE_HR";
    private static final String ROLE_PROJECT_MANAGER = "ROLE_PROJECT_MANAGER";

    private final ResourceAllocationRepository allocationRepository;
    private final EmployeeRepository employeeRepository;
    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;

    public ResourcePlanningService(ResourceAllocationRepository allocationRepository,
                                   EmployeeRepository employeeRepository,
                                   ProjectRepository projectRepository,
                                   TaskRepository taskRepository) {
        this.allocationRepository = allocationRepository;
        this.employeeRepository = employeeRepository;
        this.projectRepository = projectRepository;
        this.taskRepository = taskRepository;
    }

    // ==================== Allocation CRUD ====================

    @Transactional
    public ResourceAllocation createAllocation(Authentication authentication, Long employeeId, Long projectId,
                                               Integer allocationPercentage, LocalDate startDate, LocalDate endDate,
                                               String role) {
        assertCanManageAllocations(authentication);

        validateAllocationInput(employeeId, projectId, allocationPercentage, startDate, endDate);

        Employee employee = requireEmployee(employeeId);
        Project project = requireProject(projectId);

        // Check for overlapping allocations for same employee-project
        if (allocationRepository.existsByEmployeeIdAndProjectIdAndDateOverlap(employeeId, projectId, startDate, endDate, null)) {
            throw new IllegalArgumentException("An active allocation already exists for this employee on this project during the specified period");
        }

        // Check total allocation percentage for overlapping periods
        List<ResourceAllocation> overlapping = allocationRepository.findOverlappingAllocations(employeeId, startDate, endDate, null);
        int totalAllocation = overlapping.stream().mapToInt(ResourceAllocation::getAllocationPercentage).sum();
        if (totalAllocation + allocationPercentage > 100) {
            throw new IllegalArgumentException(
                String.format("Total allocation would exceed 100%%. Current overlapping allocations: %d%%, new allocation: %d%%",
                    totalAllocation, allocationPercentage));
        }

        ResourceAllocation allocation = new ResourceAllocation();
        allocation.setEmployee(employee);
        allocation.setProject(project);
        allocation.setAllocationPercentage(allocationPercentage);
        allocation.setStartDate(startDate);
        allocation.setEndDate(endDate);
        allocation.setRole(role);
        allocation.setStatus("ACTIVE");

        return allocationRepository.save(allocation);
    }

    @Transactional
    public ResourceAllocation updateAllocation(Authentication authentication, Long id, Integer allocationPercentage,
                                               LocalDate startDate, LocalDate endDate, String role, String status) {
        assertCanManageAllocations(authentication);

        ResourceAllocation existing = allocationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Resource allocation not found with ID: " + id));

        // If changing dates or employee/project, validate
        if (startDate != null || endDate != null) {
            LocalDate newStart = startDate != null ? startDate : existing.getStartDate();
            LocalDate newEnd = endDate != null ? endDate : existing.getEndDate();
            validateAllocationInput(existing.getEmployee().getId(), existing.getProject().getId(),
                    allocationPercentage != null ? allocationPercentage : existing.getAllocationPercentage(),
                    newStart, newEnd);
        }

        if (allocationPercentage != null) {
            if (allocationPercentage < 0 || allocationPercentage > 100) {
                throw new IllegalArgumentException("Allocation percentage must be between 0 and 100");
            }
            existing.setAllocationPercentage(allocationPercentage);
        }
        if (startDate != null) existing.setStartDate(startDate);
        if (endDate != null) existing.setEndDate(endDate);
        if (role != null) existing.setRole(role);
        if (status != null) existing.setStatus(status);

        // Re-check overlap if dates changed
        if (startDate != null || endDate != null) {
            LocalDate newStart = startDate != null ? startDate : existing.getStartDate();
            LocalDate newEnd = endDate != null ? endDate : existing.getEndDate();
            if (allocationRepository.existsByEmployeeIdAndProjectIdAndDateOverlap(
                    existing.getEmployee().getId(), existing.getProject().getId(),
                    newStart, newEnd, id)) {
                throw new IllegalArgumentException("An active allocation already exists for this employee on this project during the specified period");
            }
        }

        return allocationRepository.save(existing);
    }

    @Transactional
    public void deleteAllocation(Authentication authentication, Long id) {
        assertCanManageAllocations(authentication);
        allocationRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<ResourceAllocation> getAllAllocations() {
        return allocationRepository.findAll();
    }

    @Transactional(readOnly = true)
    public ResourceAllocation getAllocationById(Long id) {
        return allocationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Resource allocation not found with ID: " + id));
    }

    @Transactional(readOnly = true)
    public List<ResourceAllocation> getAllocationsByEmployee(Long employeeId) {
        return allocationRepository.findByEmployeeId(employeeId);
    }

    @Transactional(readOnly = true)
    public List<ResourceAllocation> getAllocationsByProject(Long projectId) {
        return allocationRepository.findByProjectId(projectId);
    }

    // ==================== Workload Calculations ====================

    @Transactional(readOnly = true)
    public EmployeeWorkload getEmployeeWorkload(Long employeeId, LocalDate referenceDate) {
        Employee employee = requireEmployee(employeeId);
        List<ResourceAllocation> activeAllocations = allocationRepository.findActiveByEmployeeId(employeeId, referenceDate);
        List<Task> tasks = taskRepository.findByEmployeeId(employeeId);

        int totalAllocation = activeAllocations.stream()
                .mapToInt(ResourceAllocation::getAllocationPercentage)
                .sum();

        long assignedTasks = tasks.size();
        long activeTasks = tasks.stream().filter(t -> "IN_PROGRESS".equals(t.getStatus())).count();
        long overdueTasks = tasks.stream()
                .filter(t -> t.getDeadline() != null && t.getDeadline().isBefore(referenceDate)
                        && !"COMPLETED".equals(t.getStatus()))
                .count();
        long completedTasks = tasks.stream().filter(t -> "COMPLETED".equals(t.getStatus())).count();

        WorkloadStatus workloadStatus = calculateWorkloadStatus(totalAllocation);

        return new EmployeeWorkload(
                employeeId,
                employee.getUser() != null ? employee.getUser().getUsername() : "Unknown",
                employee.getDepartment() != null ? employee.getDepartment().getName() : "Unassigned",
                employee.getPosition() != null ? employee.getPosition().getTitle() : "Unassigned",
                employee.getAvailability(),
                activeAllocations.stream()
                        .map(a -> new ProjectAllocationSummary(
                                a.getProject().getId(),
                                a.getProject().getName(),
                                a.getAllocationPercentage(),
                                a.getStartDate(),
                                a.getEndDate(),
                                a.getRole()))
                        .collect(Collectors.toList()),
                tasks.stream()
                        .map(t -> new TaskSummary(
                                t.getId(),
                                t.getTitle(),
                                t.getProject() != null ? t.getProject().getName() : null,
                                t.getPriority(),
                                t.getStatus(),
                                t.getDeadline()))
                        .collect(Collectors.toList()),
                totalAllocation,
                workloadStatus,
                assignedTasks,
                activeTasks,
                overdueTasks,
                completedTasks
        );
    }

    @Transactional(readOnly = true)
    public ProjectAllocation getProjectAllocation(Long projectId) {
        Project project = requireProject(projectId);
        List<ResourceAllocation> allocations = allocationRepository.findByProjectId(projectId);
        List<Task> tasks = taskRepository.findByProjectId(projectId);

        int totalAllocation = allocations.stream().mapToInt(ResourceAllocation::getAllocationPercentage).sum();

        Map<Long, Employee> employeesMap = employeeRepository.findAll().stream()
                .collect(Collectors.toMap(Employee::getId, e -> e));

        return new ProjectAllocation(
                projectId,
                project.getName(),
                project.getStatus(),
                project.getStartDate(),
                project.getEndDate(),
                allocations.stream()
                        .map(a -> new EmployeeAllocationSummary(
                                a.getEmployee().getId(),
                                a.getEmployee().getUser() != null ? a.getEmployee().getUser().getUsername() : "Unknown",
                                employeesMap.get(a.getEmployee().getId()) != null && employeesMap.get(a.getEmployee().getId()).getDepartment() != null
                                        ? employeesMap.get(a.getEmployee().getId()).getDepartment().getName() : "Unassigned",
                                a.getAllocationPercentage(),
                                a.getStartDate(),
                                a.getEndDate(),
                                a.getRole()))
                        .collect(Collectors.toList()),
                totalAllocation,
                tasks.size()
        );
    }

    @Transactional(readOnly = true)
    public ResourcePlanningDashboardStats getDashboardStats() {
        List<Employee> allEmployees = employeeRepository.findAll();
        List<Project> activeProjects = projectRepository.findAll().stream()
                .filter(p -> "IN_PROGRESS".equals(p.getStatus()) || "PLANNED".equals(p.getStatus()) || "PLANNING".equals(p.getStatus()))
                .collect(Collectors.toList());
        List<ResourceAllocation> allAllocations = allocationRepository.findAll().stream()
                .filter(a -> "ACTIVE".equals(a.getStatus()))
                .collect(Collectors.toList());

        LocalDate today = LocalDate.now();

        long totalEmployees = allEmployees.size();
        long availableEmployees = 0;
        long fullyAllocatedEmployees = 0;
        long overallocatedEmployees = 0;
        long underutilizedEmployees = 0;

        Map<Long, Integer> employeeAllocationMap = allAllocations.stream()
                .collect(Collectors.groupingBy(
                        a -> a.getEmployee().getId(),
                        Collectors.summingInt(ResourceAllocation::getAllocationPercentage)
                ));

        for (Employee employee : allEmployees) {
            int allocation = employeeAllocationMap.getOrDefault(employee.getId(), 0);
            if (allocation == 0) {
                availableEmployees++;
            } else if (allocation == 100) {
                fullyAllocatedEmployees++;
            } else if (allocation > 100) {
                overallocatedEmployees++;
            } else if (allocation < 50) {
                underutilizedEmployees++;
            }
        }

        double averageWorkload = allEmployees.stream()
                .mapToInt(e -> employeeAllocationMap.getOrDefault(e.getId(), 0))
                .average()
                .orElse(0.0);

        // Workload by department
        Map<String, Double> workloadByDept = allEmployees.stream()
                .collect(Collectors.groupingBy(
                        e -> e.getDepartment() != null ? e.getDepartment().getName() : "Unassigned",
                        Collectors.averagingInt(e -> employeeAllocationMap.getOrDefault(e.getId(), 0))
                ));

        // Allocation by project
        Map<String, Integer> allocationByProject = activeProjects.stream()
                .collect(Collectors.toMap(
                        Project::getName,
                        p -> allAllocations.stream()
                                .filter(a -> a.getProject().getId().equals(p.getId()))
                                .mapToInt(ResourceAllocation::getAllocationPercentage)
                                .sum()
                ));

        // Employee utilization distribution
        Map<String, Long> utilizationDistribution = allEmployees.stream()
                .collect(Collectors.groupingBy(
                        e -> {
                            int alloc = employeeAllocationMap.getOrDefault(e.getId(), 0);
                            if (alloc == 0) return "AVAILABLE";
                            if (alloc <= 50) return "UNDERUTILIZED";
                            if (alloc <= 80) return "OPTIMAL";
                            if (alloc <= 100) return "HIGH";
                            return "OVERALLOCATED";
                        },
                        Collectors.counting()
                ));

        // Fully allocated employees list
        List<EmployeeAllocationInfo> fullyAllocatedList = allEmployees.stream()
                .filter(e -> employeeAllocationMap.getOrDefault(e.getId(), 0) == 100)
                .map(e -> new EmployeeAllocationInfo(
                        e.getId(),
                        e.getUser() != null ? e.getUser().getUsername() : "Unknown",
                        100))
                .sorted(Comparator.comparing(EmployeeAllocationInfo::employeeName))
                .toList();

        // Underutilized employees list (allocation > 0 and < 50)
        List<EmployeeAllocationInfo> underutilizedList = allEmployees.stream()
                .filter(e -> {
                    int alloc = employeeAllocationMap.getOrDefault(e.getId(), 0);
                    return alloc > 0 && alloc < 50;
                })
                .map(e -> new EmployeeAllocationInfo(
                        e.getId(),
                        e.getUser() != null ? e.getUser().getUsername() : "Unknown",
                        employeeAllocationMap.get(e.getId())))
                .sorted(Comparator.comparingInt(EmployeeAllocationInfo::allocationPercentage))
                .toList();

        // Workload trend (last 6 months)
        List<WorkloadTrendPoint> trend = new ArrayList<>();
        for (int i = 5; i >= 0; i--) {
            LocalDate monthStart = today.minusMonths(i).withDayOfMonth(1);
            LocalDate monthEnd = monthStart.plusMonths(1).minusDays(1);
            List<ResourceAllocation> monthAllocations = allAllocations.stream()
                    .filter(a -> a.getStartDate().isBefore(monthEnd) && a.getEndDate().isAfter(monthStart))
                    .collect(Collectors.toList());
            double avgWorkload = monthAllocations.stream()
                    .mapToInt(ResourceAllocation::getAllocationPercentage)
                    .average()
                    .orElse(0.0);
            trend.add(new WorkloadTrendPoint(
                    monthStart.getYear() + "-" + String.format("%02d", monthStart.getMonthValue()),
                    avgWorkload
            ));
        }

        return new ResourcePlanningDashboardStats(
                totalEmployees,
                availableEmployees,
                fullyAllocatedEmployees,
                overallocatedEmployees,
                underutilizedEmployees,
                activeProjects.size(),
                Math.round(averageWorkload * 100.0) / 100.0,
                workloadByDept,
                allocationByProject,
                utilizationDistribution,
                trend,
                fullyAllocatedList,
                underutilizedList
        );
    }

    // ==================== Helpers ====================

    private void validateAllocationInput(Long employeeId, Long projectId, Integer allocationPercentage,
                                         LocalDate startDate, LocalDate endDate) {
        if (employeeId == null) throw new IllegalArgumentException("Employee ID is required");
        if (projectId == null) throw new IllegalArgumentException("Project ID is required");
        if (allocationPercentage == null || allocationPercentage < 0 || allocationPercentage > 100) {
            throw new IllegalArgumentException("Allocation percentage must be between 0 and 100");
        }
        if (startDate == null) throw new IllegalArgumentException("Start date is required");
        if (endDate == null) throw new IllegalArgumentException("End date is required");
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End date must be after start date");
        }
    }

    private Employee requireEmployee(Long employeeId) {
        return employeeRepository.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found with ID: " + employeeId));
    }

    private Project requireProject(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found with ID: " + projectId));
    }

    private WorkloadStatus calculateWorkloadStatus(int allocationPercentage) {
        if (allocationPercentage == 0) return WorkloadStatus.AVAILABLE;
        if (allocationPercentage <= 50) return WorkloadStatus.UNDERUTILIZED;
        if (allocationPercentage <= 80) return WorkloadStatus.OPTIMAL;
        if (allocationPercentage <= 100) return WorkloadStatus.HIGH;
        return WorkloadStatus.OVERALLOCATED;
    }

    private boolean isAdmin(Authentication authentication) {
        if (authentication == null) return false;
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            if (ROLE_ADMIN.equalsIgnoreCase(authority.getAuthority())) {
                return true;
            }
        }
        return false;
    }

    private boolean isHr(Authentication authentication) {
        if (authentication == null) return false;
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            if (ROLE_HR.equalsIgnoreCase(authority.getAuthority()) || ROLE_ADMIN.equalsIgnoreCase(authority.getAuthority())) {
                return true;
            }
        }
        return false;
    }

    private boolean isProjectManager(Authentication authentication) {
        if (authentication == null) return false;
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            if (ROLE_PROJECT_MANAGER.equalsIgnoreCase(authority.getAuthority()) || ROLE_ADMIN.equalsIgnoreCase(authority.getAuthority())) {
                return true;
            }
        }
        return false;
    }

    private boolean canManageAllocations(Authentication authentication) {
        return isAdmin(authentication) || isHr(authentication);
    }

    private void assertCanManageAllocations(Authentication authentication) {
        if (!canManageAllocations(authentication)) {
            throw new AccessDeniedException("Only HR managers and administrators can manage resource allocations");
        }
    }

    // ==================== Data Transfer Records ====================

    public record EmployeeWorkload(
            Long employeeId,
            String employeeName,
            String department,
            String position,
            String availability,
            List<ProjectAllocationSummary> currentProjects,
            List<TaskSummary> currentTasks,
            int totalAllocation,
            WorkloadStatus workloadStatus,
            long assignedTasks,
            long activeTasks,
            long overdueTasks,
            long completedTasks
    ) {}

    public record ProjectAllocationSummary(
            Long projectId,
            String projectName,
            int allocationPercentage,
            LocalDate startDate,
            LocalDate endDate,
            String role
    ) {}

    public record TaskSummary(
            Long taskId,
            String title,
            String projectName,
            String priority,
            String status,
            LocalDate deadline
    ) {}

    public record ProjectAllocation(
            Long projectId,
            String projectName,
            String projectStatus,
            LocalDate projectStartDate,
            LocalDate projectEndDate,
            List<EmployeeAllocationSummary> allocations,
            int totalAllocation,
            int taskCount
    ) {}

    public record EmployeeAllocationSummary(
            Long employeeId,
            String employeeName,
            String department,
            int allocationPercentage,
            LocalDate startDate,
            LocalDate endDate,
            String role
    ) {}

    public record EmployeeAllocationInfo(
            Long employeeId,
            String employeeName,
            int allocationPercentage
    ) {}

    public record ResourcePlanningDashboardStats(
            long totalEmployees,
            long availableEmployees,
            long fullyAllocatedEmployees,
            long overallocatedEmployees,
            long underutilizedEmployees,
            int activeProjects,
            double averageWorkload,
            Map<String, Double> workloadByDepartment,
            Map<String, Integer> allocationByProject,
            Map<String, Long> utilizationDistribution,
            List<WorkloadTrendPoint> workloadTrend,
            List<EmployeeAllocationInfo> fullyAllocatedEmployeesList,
            List<EmployeeAllocationInfo> underutilizedEmployeesList
    ) {}

    public record WorkloadTrendPoint(
            String period,
            double averageWorkload
    ) {}

    public enum WorkloadStatus {
        AVAILABLE,
        UNDERUTILIZED,
        OPTIMAL,
        HIGH,
        OVERALLOCATED
    }
}