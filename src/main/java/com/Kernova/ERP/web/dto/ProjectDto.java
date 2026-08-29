package com.Kernova.ERP.web.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public class ProjectDto {

    private Long id;
    private Long clientId;
    private Long contractId;

    @NotBlank(message = "Project name is required")
    @Size(min = 3, max = 100, message = "Project name must be between 3 and 100 characters")
    private String name;

    @Size(max = 500, message = "Description cannot exceed 500 characters")
    private String description;

    @DecimalMin(value = "0.0", message = "Budget must be positive")
    @DecimalMax(value = "999999999.99", message = "Budget cannot exceed 999,999,999.99")
    private BigDecimal budget;

    @Pattern(regexp = "^(LOW|MEDIUM|HIGH)$", message = "Priority must be LOW, MEDIUM, or HIGH")
    private String priority;

    @Pattern(regexp = "^(PLANNED|IN_PROGRESS|COMPLETED|CANCELLED|DELAYED)$", message = "Invalid status")
    private String status;

    @Pattern(regexp = "^(INITIATION|PLANNING|EXECUTION|MONITORING|CLOSING|CLOSURE)$", message = "Invalid phase")
    private String currentPhase;

    @Min(value = 0, message = "Progress cannot be negative")
    @Max(value = 100, message = "Progress cannot exceed 100")
    private Integer progress;

    private LocalDate startDate;
    private LocalDate endDate;


    public ProjectDto() {}

    public ProjectDto(Long id, Long clientId, Long contractId, String name, String description, BigDecimal budget,
                      String priority, String status, String currentPhase, Integer progress, LocalDate startDate, LocalDate endDate) {
        this.id = id;
        this.clientId = clientId;
        this.contractId = contractId;
        this.name = name;
        this.description = description;
        this.budget = budget;
        this.priority = priority;
        this.status = status;
        this.currentPhase = currentPhase;
        this.progress = progress;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getClientId() {
        return clientId;
    }

    public void setClientId(Long clientId) {
        this.clientId = clientId;
    }

    public Long getContractId() {
        return contractId;
    }

    public void setContractId(Long contractId) {
        this.contractId = contractId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getBudget() {
        return budget;
    }

    public void setBudget(BigDecimal budget) {
        this.budget = budget;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCurrentPhase() {
        return currentPhase;
    }

    public void setCurrentPhase(String currentPhase) {
        this.currentPhase = currentPhase;
    }

    public Integer getProgress() {
        return progress;
    }

    public void setProgress(Integer progress) {
        this.progress = progress;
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
}
