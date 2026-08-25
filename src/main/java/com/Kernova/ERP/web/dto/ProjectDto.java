package com.Kernova.ERP.web.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ProjectDto {

    private Long id;
    private Long clientId;
    private Long contractId;
    private String name;
    private String description;
    private BigDecimal budget;
    private String priority;
    private String status;
    private String currentPhase;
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
