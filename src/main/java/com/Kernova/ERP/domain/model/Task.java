package com.Kernova.ERP.domain.model;

import java.time.LocalDate;

public class Task {

    private Long id;
    private Project project;
    private Employee employee;
    private String title;
    private String description;
    private String priority;
    private String status;
    private LocalDate deadline;

    public Task() {
    }

    public Task(Long id, Project project, Employee employee, String title, String description, String priority, String status, LocalDate deadline) {
        this.id = id;
        this.project = project;
        this.employee = employee;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.status = status;
        this.deadline = deadline;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Project getProject() { return project; }
    public void setProject(Project project) { this.project = project; }

    public Employee getEmployee() { return employee; }
    public void setEmployee(Employee employee) { this.employee = employee; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDate getDeadline() { return deadline; }
    public void setDeadline(LocalDate deadline) { this.deadline = deadline; }
}
