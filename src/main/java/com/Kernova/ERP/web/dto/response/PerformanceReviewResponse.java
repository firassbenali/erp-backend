package com.Kernova.ERP.web.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class PerformanceReviewResponse {

    private Long id;
    private Long employeeId;
    private String employeeName;
    private Long reviewerId;
    private String reviewerName;
    private String reviewPeriod;
    private LocalDate reviewDate;
    private String status;
    private Double overallScore;
    private String comments;
    private String strengths;
    private String improvementAreas;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<PerformanceEvaluationResponse> evaluations;

    public PerformanceReviewResponse() {
    }

    public PerformanceReviewResponse(Long id, Long employeeId, String employeeName, Long reviewerId,
                                     String reviewerName, String reviewPeriod, LocalDate reviewDate,
                                     String status, Double overallScore, String comments, String strengths,
                                     String improvementAreas, LocalDateTime createdAt, LocalDateTime updatedAt,
                                     List<PerformanceEvaluationResponse> evaluations) {
        this.id = id;
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.reviewerId = reviewerId;
        this.reviewerName = reviewerName;
        this.reviewPeriod = reviewPeriod;
        this.reviewDate = reviewDate;
        this.status = status;
        this.overallScore = overallScore;
        this.comments = comments;
        this.strengths = strengths;
        this.improvementAreas = improvementAreas;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.evaluations = evaluations;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public Long getReviewerId() {
        return reviewerId;
    }

    public void setReviewerId(Long reviewerId) {
        this.reviewerId = reviewerId;
    }

    public String getReviewerName() {
        return reviewerName;
    }

    public void setReviewerName(String reviewerName) {
        this.reviewerName = reviewerName;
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Double getOverallScore() {
        return overallScore;
    }

    public void setOverallScore(Double overallScore) {
        this.overallScore = overallScore;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public List<PerformanceEvaluationResponse> getEvaluations() {
        return evaluations;
    }

    public void setEvaluations(List<PerformanceEvaluationResponse> evaluations) {
        this.evaluations = evaluations;
    }
}
