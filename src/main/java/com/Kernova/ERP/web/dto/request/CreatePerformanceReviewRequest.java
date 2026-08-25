package com.Kernova.ERP.web.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public class CreatePerformanceReviewRequest {

    @NotNull(message = "Employee ID is required")
    private Long employeeId;

    private Long reviewerId;

    @NotBlank(message = "Review period is required")
    @Size(max = 50, message = "Review period must not exceed 50 characters")
    private String reviewPeriod;

    @NotNull(message = "Review date is required")
    private LocalDate reviewDate;

    @Size(max = 2000, message = "Comments must not exceed 2000 characters")
    private String comments;

    @Size(max = 2000, message = "Strengths must not exceed 2000 characters")
    private String strengths;

    @Size(max = 2000, message = "Improvement areas must not exceed 2000 characters")
    private String improvementAreas;

    @Valid
    private List<PerformanceEvaluationRequest> evaluations;

    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    public Long getReviewerId() {
        return reviewerId;
    }

    public void setReviewerId(Long reviewerId) {
        this.reviewerId = reviewerId;
    }

    public String getReviewPeriod() {
        return reviewPeriod;
    }

    public void setReviewPeriod(String reviewPeriod) {
        this.reviewPeriod = reviewPeriod;
    }

    public LocalDate getReviewDate() {
        return reviewDate;
    }

    public void setReviewDate(LocalDate reviewDate) {
        this.reviewDate = reviewDate;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public String getStrengths() {
        return strengths;
    }

    public void setStrengths(String strengths) {
        this.strengths = strengths;
    }

    public String getImprovementAreas() {
        return improvementAreas;
    }

    public void setImprovementAreas(String improvementAreas) {
        this.improvementAreas = improvementAreas;
    }

    public List<PerformanceEvaluationRequest> getEvaluations() {
        return evaluations;
    }

    public void setEvaluations(List<PerformanceEvaluationRequest> evaluations) {
        this.evaluations = evaluations;
    }
}
