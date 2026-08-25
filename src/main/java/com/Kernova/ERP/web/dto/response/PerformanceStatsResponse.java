package com.Kernova.ERP.web.dto.response;

import java.util.List;

public class PerformanceStatsResponse {

    private Double companyAverageScore;
    private long completedReviews;
    private long pendingReviews;
    private List<DepartmentAverage> departmentAverages;
    private List<EmployeeScore> topPerformers;
    private List<EmployeeScore> needsImprovement;
    private List<PeriodTrendPoint> trend;

    public PerformanceStatsResponse() {
    }

    public PerformanceStatsResponse(Double companyAverageScore, long completedReviews, long pendingReviews,
                                    List<DepartmentAverage> departmentAverages, List<EmployeeScore> topPerformers,
                                    List<EmployeeScore> needsImprovement, List<PeriodTrendPoint> trend) {
        this.companyAverageScore = companyAverageScore;
        this.completedReviews = completedReviews;
        this.pendingReviews = pendingReviews;
        this.departmentAverages = departmentAverages;
        this.topPerformers = topPerformers;
        this.needsImprovement = needsImprovement;
        this.trend = trend;
    }

    public static class DepartmentAverage {
        private Long departmentId;
        private String departmentName;
        private Double averageScore;
        private long reviewCount;

        public DepartmentAverage(Long departmentId, String departmentName, Double averageScore, long reviewCount) {
            this.departmentId = departmentId;
            this.departmentName = departmentName;
            this.averageScore = averageScore;
            this.reviewCount = reviewCount;
        }

        public Long getDepartmentId() {
            return departmentId;
        }

        public String getDepartmentName() {
            return departmentName;
        }

        public Double getAverageScore() {
            return averageScore;
        }

        public long getReviewCount() {
            return reviewCount;
        }
    }

    public static class EmployeeScore {
        private Long employeeId;
        private String employeeName;
        private Double averageScore;
        private long reviewCount;

        public EmployeeScore(Long employeeId, String employeeName, Double averageScore, long reviewCount) {
            this.employeeId = employeeId;
            this.employeeName = employeeName;
            this.averageScore = averageScore;
            this.reviewCount = reviewCount;
        }

        public Long getEmployeeId() {
            return employeeId;
        }

        public String getEmployeeName() {
            return employeeName;
        }

        public Double getAverageScore() {
            return averageScore;
        }

        public long getReviewCount() {
            return reviewCount;
        }
    }

    public static class PeriodTrendPoint {
        private String periodLabel;
        private Double averageScore;
        private long reviewCount;

        public PeriodTrendPoint(String periodLabel, Double averageScore, long reviewCount) {
            this.periodLabel = periodLabel;
            this.averageScore = averageScore;
            this.reviewCount = reviewCount;
        }

        public String getPeriodLabel() {
            return periodLabel;
        }

        public Double getAverageScore() {
            return averageScore;
        }

        public long getReviewCount() {
            return reviewCount;
        }
    }

    public Double getCompanyAverageScore() {
        return companyAverageScore;
    }

    public long getCompletedReviews() {
        return completedReviews;
    }

    public long getPendingReviews() {
        return pendingReviews;
    }

    public List<DepartmentAverage> getDepartmentAverages() {
        return departmentAverages;
    }

    public List<EmployeeScore> getTopPerformers() {
        return topPerformers;
    }

    public List<EmployeeScore> getNeedsImprovement() {
        return needsImprovement;
    }

    public List<PeriodTrendPoint> getTrend() {
        return trend;
    }
}
