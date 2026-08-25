package com.Kernova.ERP.web.controller;

import com.Kernova.ERP.domain.model.ResourceAllocation;
import com.Kernova.ERP.service.resourceplanning.ResourcePlanningService;
import com.Kernova.ERP.web.dto.request.CreateResourceAllocationRequest;
import com.Kernova.ERP.web.dto.request.UpdateResourceAllocationRequest;
import com.Kernova.ERP.web.dto.response.EmployeeWorkloadResponse;
import com.Kernova.ERP.web.dto.response.ProjectAllocationResponse;
import com.Kernova.ERP.web.dto.response.ResourceAllocationResponse;
import com.Kernova.ERP.web.dto.response.ResourcePlanningDashboardStatsResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/resource-planning")
public class ResourcePlanningController {

    private final ResourcePlanningService resourcePlanningService;

    public ResourcePlanningController(ResourcePlanningService resourcePlanningService) {
        this.resourcePlanningService = resourcePlanningService;
    }

    // ==================== Dashboard ====================

    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('ADMIN') or hasRole('HR') or hasRole('PROJECT_MANAGER')")
    public ResponseEntity<ResourcePlanningDashboardStatsResponse> getDashboardStats() {
        ResourcePlanningService.ResourcePlanningDashboardStats stats = resourcePlanningService.getDashboardStats();
        return ResponseEntity.ok(new ResourcePlanningDashboardStatsResponse(stats));
    }

    // ==================== Allocations ====================

    @PostMapping("/allocations")
    @PreAuthorize("hasRole('ADMIN') or hasRole('HR')")
    public ResponseEntity<ResourceAllocationResponse> createAllocation(
            Authentication authentication,
            @Valid @RequestBody CreateResourceAllocationRequest request) {

        ResourceAllocation allocation = resourcePlanningService.createAllocation(
                authentication,
                request.getEmployeeId(),
                request.getProjectId(),
                request.getAllocationPercentage(),
                request.getStartDate(),
                request.getEndDate(),
                request.getRole()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(allocation));
    }

    @GetMapping("/allocations")
    @PreAuthorize("hasRole('ADMIN') or hasRole('HR') or hasRole('PROJECT_MANAGER')")
    public ResponseEntity<List<ResourceAllocationResponse>> getAllAllocations() {
        List<ResourceAllocationResponse> allocations = resourcePlanningService.getAllAllocations().stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(allocations);
    }

    @GetMapping("/allocations/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('HR') or hasRole('PROJECT_MANAGER')")
    public ResponseEntity<ResourceAllocationResponse> getAllocationById(@PathVariable Long id) {
        ResourceAllocation allocation = resourcePlanningService.getAllocationById(id);
        return ResponseEntity.ok(toResponse(allocation));
    }

    @PutMapping("/allocations/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('HR')")
    public ResponseEntity<ResourceAllocationResponse> updateAllocation(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody UpdateResourceAllocationRequest request) {

        ResourceAllocation allocation = resourcePlanningService.updateAllocation(
                authentication,
                id,
                request.getAllocationPercentage(),
                request.getStartDate(),
                request.getEndDate(),
                request.getRole(),
                request.getStatus()
        );

        return ResponseEntity.ok(toResponse(allocation));
    }

    @DeleteMapping("/allocations/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('HR')")
    public ResponseEntity<Void> deleteAllocation(Authentication authentication, @PathVariable Long id) {
        resourcePlanningService.deleteAllocation(authentication, id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/allocations/employee/{employeeId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('HR') or hasRole('PROJECT_MANAGER')")
    public ResponseEntity<List<ResourceAllocationResponse>> getAllocationsByEmployee(@PathVariable Long employeeId) {
        List<ResourceAllocationResponse> allocations = resourcePlanningService.getAllocationsByEmployee(employeeId).stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(allocations);
    }

    @GetMapping("/allocations/project/{projectId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('HR') or hasRole('PROJECT_MANAGER')")
    public ResponseEntity<List<ResourceAllocationResponse>> getAllocationsByProject(@PathVariable Long projectId) {
        List<ResourceAllocationResponse> allocations = resourcePlanningService.getAllocationsByProject(projectId).stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(allocations);
    }

    // ==================== Employee Workload ====================

    @GetMapping("/employees/{employeeId}/workload")
    @PreAuthorize("hasRole('ADMIN') or hasRole('HR') or hasRole('PROJECT_MANAGER')")
    public ResponseEntity<EmployeeWorkloadResponse> getEmployeeWorkload(
            @PathVariable Long employeeId,
            @RequestParam(required = false) String referenceDate) {

        java.time.LocalDate date = referenceDate != null ? java.time.LocalDate.parse(referenceDate) : java.time.LocalDate.now();
        ResourcePlanningService.EmployeeWorkload workload = resourcePlanningService.getEmployeeWorkload(employeeId, date);
        return ResponseEntity.ok(new EmployeeWorkloadResponse(workload));
    }

    // ==================== Project Allocation ====================

    @GetMapping("/projects/{projectId}/allocation")
    @PreAuthorize("hasRole('ADMIN') or hasRole('HR') or hasRole('PROJECT_MANAGER')")
    public ResponseEntity<ProjectAllocationResponse> getProjectAllocation(@PathVariable Long projectId) {
        ResourcePlanningService.ProjectAllocation allocation = resourcePlanningService.getProjectAllocation(projectId);
        return ResponseEntity.ok(new ProjectAllocationResponse(allocation));
    }

    // ==================== Helper ====================

    private ResourceAllocationResponse toResponse(ResourceAllocation allocation) {
        return new ResourceAllocationResponse(
                allocation.getId(),
                allocation.getEmployee() != null ? allocation.getEmployee().getId() : null,
                allocation.getEmployee() != null && allocation.getEmployee().getUser() != null
                        ? allocation.getEmployee().getUser().getUsername() : null,
                allocation.getProject() != null ? allocation.getProject().getId() : null,
                allocation.getProject() != null ? allocation.getProject().getName() : null,
                allocation.getAllocationPercentage(),
                allocation.getStartDate(),
                allocation.getEndDate(),
                allocation.getRole(),
                allocation.getStatus()
        );
    }
}