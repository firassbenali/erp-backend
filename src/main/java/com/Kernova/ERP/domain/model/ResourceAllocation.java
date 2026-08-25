package com.Kernova.ERP.domain.model;

import java.time.LocalDate;

public class ResourceAllocation {

    private Long id;
    private Employee employee;
    private Project project;
    private Integer allocationPercentage;
    private LocalDate startDate;
    private LocalDate endDate;
    private String role;
    private String status;

    public ResourceAllocation() {
    }

    public ResourceAllocation(Long id, Employee employee, Project project, Integer allocationPercentage,
                              LocalDate startDate, LocalDate endDate, String role, String status) {
        this.id = id;
        this.employee = employee;
        this.project = project;
        this.allocationPercentage = allocationPercentage;
        this.startDate = startDate;
        this.endDate = endDate;
        this.role = role;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Employee getEmployee() {
        return employee;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }

    public Project getProject() {
        return project;
    }

    public void setProject(Project project) {
        this.project = project;
    }

    public Integer getAllocationPercentage() {
        return allocationPercentage;
    }

    public void setAllocationPercentage(Integer allocationPercentage) {
        this.allocationPercentage = allocationPercentage;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}