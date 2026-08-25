package com.Kernova.ERP.web.dto.response;

import java.util.List;

public class EmployeePerformanceSummaryResponse {

    private Long employeeId;
    private String employeeName;
    private String departmentName;
    private String positionTitle;
    private Double averageScore;
    private Double lastScore;
    private long reviewCount;
    private List<CriterionBreakdown> criterionBreakdown;
    private List<PerformanceReviewResponse> reviews;

    public static class CriterionBreakdown {
        private Long criterionId;
        private String criterionName;
        private Double weight;
        private Double averageScore;
        private long evaluationCount;

        public CriterionBreakdown(Long criterionId, String criterionName, Double weight,
                                  Double averageScore, long evaluationCount) {
            this.criterionId = criterionId;
            this.criterionName = criterionName;
            this.weight = weight;
            this.averageScore = averageScore;
            this.evaluationCount = evaluationCount;
        }

        public Long getCriterionId() {
            return criterionId;
        }

        public String getCriterionName() {
            return criterionName;
        }

        public Double getWeight() {
            return weight;
        }

        public Double getAverageScore() {
            return averageScore;
        }

        public long getEvaluationCount() {
            return evaluationCount;
        }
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

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public String getPositionTitle() {
        return positionTitle;
    }

    public void setPositionTitle(String positionTitle) {
        this.positionTitle = positionTitle;
    }

    public Double getAverageScore() {
        return averageScore;
    }

    public void setAverageScore(Double averageScore) {
        this.averageScore = averageScore;
    }

    public Double getLastScore() {
        return lastScore;
    }

    public void setLastScore(Double lastScore) {
        this.lastScore = lastScore;
    }

    public long getReviewCount() {
        return reviewCount;
    }

    public void setReviewCount(long reviewCount) {
        this.reviewCount = reviewCount;
    }

    public List<CriterionBreakdown> getCriterionBreakdown() {
        return criterionBreakdown;
    }

    public void setCriterionBreakdown(List<CriterionBreakdown> criterionBreakdown) {
        this.criterionBreakdown = criterionBreakdown;
    }

    public List<PerformanceReviewResponse> getReviews() {
        return reviews;
    }

    public void setReviews(List<PerformanceReviewResponse> reviews) {
        this.reviews = reviews;
    }
}
