package com.Kernova.ERP.web.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public class CreateEmployeeRequest {

    @NotNull(message = "User ID is required")
    private Long userId;

    @NotNull(message = "Department ID is required")
    private Long departmentId;

    @NotNull(message = "Position ID is required")
    private Long positionId;

    @Size(max = 20, message = "Phone must not exceed 20 characters")
    private String phone;

    private LocalDate hireDate;

    @Size(max = 30, message = "Availability must not exceed 30 characters")
    private String availability;

    public CreateEmployeeRequest() {
    }

    public CreateEmployeeRequest(Long userId, Long departmentId, Long positionId, String phone, LocalDate hireDate, String availability) {
        this.userId = userId;
        this.departmentId = departmentId;
        this.positionId = positionId;
        this.phone = phone;
        this.hireDate = hireDate;
        this.availability = availability;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(Long departmentId) {
        this.departmentId = departmentId;
    }

    public Long getPositionId() {
        return positionId;
    }

    public void setPositionId(Long positionId) {
        this.positionId = positionId;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public LocalDate getHireDate() {
        return hireDate;
    }

    public void setHireDate(LocalDate hireDate) {
        this.hireDate = hireDate;
    }

    public String getAvailability() {
        return availability;
    }

    public void setAvailability(String availability) {
        this.availability = availability;
    }
}
