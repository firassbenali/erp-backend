package com.Kernova.ERP.web.dto.request;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public class UpdateResourceAllocationRequest {

    @Min(value = 0, message = "Allocation percentage must be at least 0")
    @Max(value = 100, message = "Allocation percentage cannot exceed 100")
    private Integer allocationPercentage;

    private LocalDate startDate;
    private LocalDate endDate;

    @Size(max = 100, message = "Role cannot exceed 100 characters")
    private String role;

    @Pattern(regexp = "^(ACTIVE|INACTIVE|COMPLETED)$", message = "Status must be ACTIVE, INACTIVE, or COMPLETED")
    private String status;

    // Getters and setters
    public Integer getAllocationPercentage() { return allocationPercentage; }
    public void setAllocationPercentage(Integer allocationPercentage) { this.allocationPercentage = allocationPercentage; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}