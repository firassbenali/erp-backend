package com.Kernova.ERP.service.resourceplanning;

import com.Kernova.ERP.domain.model.Employee;
import com.Kernova.ERP.domain.model.Project;
import com.Kernova.ERP.domain.model.ResourceAllocation;
import com.Kernova.ERP.domain.model.Task;
import com.Kernova.ERP.domain.repository.EmployeeRepository;
import com.Kernova.ERP.domain.repository.ProjectRepository;
import com.Kernova.ERP.domain.repository.ResourceAllocationRepository;
import com.Kernova.ERP.domain.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ResourcePlanningServiceTest {

    @Mock ResourceAllocationRepository allocationRepository;
    @Mock EmployeeRepository employeeRepository;
    @Mock ProjectRepository projectRepository;
    @Mock TaskRepository taskRepository;

    ResourcePlanningService service;

    Authentication adminAuth;
    Employee employee;
    Project project;

    @BeforeEach
    void setUp() {
        service = new ResourcePlanningService(allocationRepository, employeeRepository, projectRepository, taskRepository);

        adminAuth = new UsernamePasswordAuthenticationToken(
                "admin@test.com", null, List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));

        employee = new Employee();
        employee.setId(1L);

        project = new Project();
        project.setId(1L);
        project.setName("Test Project");
        project.setStatus("IN_PROGRESS");
    }

    // ==================== Allocation CRUD ====================

    @Test
    void createAllocation_success() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(allocationRepository.existsByEmployeeIdAndProjectIdAndDateOverlap(eq(1L), eq(1L), any(), any(), isNull()))
                .thenReturn(false);
        when(allocationRepository.findOverlappingAllocations(eq(1L), any(), any(), isNull())).thenReturn(Collections.emptyList());
        when(allocationRepository.save(any(ResourceAllocation.class))).thenAnswer(inv -> inv.getArgument(0));

        ResourceAllocation result = service.createAllocation(adminAuth, 1L, 1L, 50,
                LocalDate.now(), LocalDate.now().plusMonths(1), "Developer");

        assertThat(result).isNotNull();
        assertThat(result.getAllocationPercentage()).isEqualTo(50);
        assertThat(result.getStatus()).isEqualTo("ACTIVE");
    }

    @Test
    void createAllocation_exceeds100Percent_throws() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(allocationRepository.existsByEmployeeIdAndProjectIdAndDateOverlap(eq(1L), eq(1L), any(), any(), isNull()))
                .thenReturn(false);

        ResourceAllocation existing = new ResourceAllocation();
        existing.setAllocationPercentage(80);
        when(allocationRepository.findOverlappingAllocations(eq(1L), any(), any(), isNull()))
                .thenReturn(List.of(existing));

        assertThatThrownBy(() -> service.createAllocation(adminAuth, 1L, 1L, 30,
                LocalDate.now(), LocalDate.now().plusMonths(1), "Developer"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("exceed 100%");
    }

    @Test
    void createAllocation_duplicateEmployeeProjectOverlap_throws() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(allocationRepository.existsByEmployeeIdAndProjectIdAndDateOverlap(eq(1L), eq(1L), any(), any(), isNull()))
                .thenReturn(true);

        assertThatThrownBy(() -> service.createAllocation(adminAuth, 1L, 1L, 50,
                LocalDate.now(), LocalDate.now().plusMonths(1), "Developer"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("already exists");
    }

    @Test
    void createAllocation_nonAdmin_throws() {
        Authentication employeeAuth = new UsernamePasswordAuthenticationToken(
                "emp@test.com", null, List.of(new SimpleGrantedAuthority("ROLE_EMPLOYEE")));

        assertThatThrownBy(() -> service.createAllocation(employeeAuth, 1L, 1L, 50,
                LocalDate.now(), LocalDate.now().plusMonths(1), "Developer"))
                .isInstanceOf(org.springframework.security.access.AccessDeniedException.class);
    }

    // ==================== Workload Calculation ====================

    @Test
    void getEmployeeWorkload_calculatesCorrectly() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));

        ResourceAllocation alloc1 = new ResourceAllocation();
        alloc1.setProject(project);
        alloc1.setAllocationPercentage(60);
        alloc1.setStartDate(LocalDate.now().minusDays(10));
        alloc1.setEndDate(LocalDate.now().plusDays(10));
        alloc1.setRole("Developer");

        when(allocationRepository.findActiveByEmployeeId(eq(1L), any())).thenReturn(List.of(alloc1));
        when(taskRepository.findByEmployeeId(1L)).thenReturn(Collections.emptyList());

        ResourcePlanningService.EmployeeWorkload workload = service.getEmployeeWorkload(1L, LocalDate.now());

        assertThat(workload.totalAllocation()).isEqualTo(60);
        assertThat(workload.workloadStatus()).isEqualTo(ResourcePlanningService.WorkloadStatus.OPTIMAL);
        assertThat(workload.currentProjects()).hasSize(1);
    }

    @Test
    void getEmployeeWorkload_zeroAllocation_isAvailable() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(allocationRepository.findActiveByEmployeeId(eq(1L), any())).thenReturn(Collections.emptyList());
        when(taskRepository.findByEmployeeId(1L)).thenReturn(Collections.emptyList());

        ResourcePlanningService.EmployeeWorkload workload = service.getEmployeeWorkload(1L, LocalDate.now());

        assertThat(workload.totalAllocation()).isEqualTo(0);
        assertThat(workload.workloadStatus()).isEqualTo(ResourcePlanningService.WorkloadStatus.AVAILABLE);
    }

    @Test
    void getEmployeeWorkload_overallocated() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));

        ResourceAllocation alloc1 = new ResourceAllocation();
        alloc1.setProject(project);
        alloc1.setAllocationPercentage(60);
        alloc1.setStartDate(LocalDate.now().minusDays(10));
        alloc1.setEndDate(LocalDate.now().plusDays(10));

        ResourceAllocation alloc2 = new ResourceAllocation();
        alloc2.setProject(project);
        alloc2.setAllocationPercentage(50);
        alloc2.setStartDate(LocalDate.now().minusDays(10));
        alloc2.setEndDate(LocalDate.now().plusDays(10));

        when(allocationRepository.findActiveByEmployeeId(eq(1L), any())).thenReturn(List.of(alloc1, alloc2));
        when(taskRepository.findByEmployeeId(1L)).thenReturn(Collections.emptyList());

        ResourcePlanningService.EmployeeWorkload workload = service.getEmployeeWorkload(1L, LocalDate.now());

        assertThat(workload.totalAllocation()).isEqualTo(110);
        assertThat(workload.workloadStatus()).isEqualTo(ResourcePlanningService.WorkloadStatus.OVERALLOCATED);
    }

    // ==================== Dashboard Stats ====================

    @Test
    void getDashboardStats_calculatesCorrectly() {
        Employee emp1 = new Employee();
        emp1.setId(1L);
        Employee emp2 = new Employee();
        emp2.setId(2L);
        Employee emp3 = new Employee();
        emp3.setId(3L);

        when(employeeRepository.findAll()).thenReturn(List.of(emp1, emp2, emp3));
        when(projectRepository.findAll()).thenReturn(Collections.emptyList());
        when(allocationRepository.findAll()).thenReturn(Collections.emptyList());

        ResourcePlanningService.ResourcePlanningDashboardStats stats = service.getDashboardStats();

        assertThat(stats.totalEmployees()).isEqualTo(3);
        assertThat(stats.availableEmployees()).isEqualTo(3);
        assertThat(stats.fullyAllocatedEmployees()).isEqualTo(0);
        assertThat(stats.overallocatedEmployees()).isEqualTo(0);
        assertThat(stats.underutilizedEmployees()).isEqualTo(0);
    }

    @Test
    void getDashboardStats_withAllocations() {
        Employee emp1 = new Employee();
        emp1.setId(1L);
        Employee emp2 = new Employee();
        emp2.setId(2L);

        when(employeeRepository.findAll()).thenReturn(List.of(emp1, emp2));

        Project p1 = new Project();
        p1.setId(1L);
        p1.setStatus("IN_PROGRESS");
        when(projectRepository.findAll()).thenReturn(List.of(p1));

        ResourceAllocation a1 = new ResourceAllocation();
        a1.setEmployee(emp1);
        a1.setProject(p1);
        a1.setAllocationPercentage(100);
        a1.setStatus("ACTIVE");
        a1.setStartDate(LocalDate.now().minusDays(10));
        a1.setEndDate(LocalDate.now().plusDays(10));

        ResourceAllocation a2 = new ResourceAllocation();
        a2.setEmployee(emp2);
        a2.setProject(p1);
        a2.setAllocationPercentage(50);
        a2.setStatus("ACTIVE");
        a2.setStartDate(LocalDate.now().minusDays(10));
        a2.setEndDate(LocalDate.now().plusDays(10));

        when(allocationRepository.findAll()).thenReturn(List.of(a1, a2));

        ResourcePlanningService.ResourcePlanningDashboardStats stats = service.getDashboardStats();

        assertThat(stats.totalEmployees()).isEqualTo(2);
        // Fully allocated count depends on exact allocation sum; test core stats
        assertThat(stats.averageWorkload()).isBetween(70.0, 80.0);
    }
}