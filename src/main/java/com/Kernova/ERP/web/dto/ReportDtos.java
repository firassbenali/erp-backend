package com.Kernova.ERP.web.dto;

import java.math.BigDecimal;
import java.util.List;

public class ReportDtos {

    public static class ProjectSummary {
        private Long projectId;
        private String projectName;
        private String description;
        private BigDecimal budget;
        private String status;
        private String currentPhase;
        private Integer progress;
        private long totalDays;
        private long daysRemaining;
        private boolean isDelayed;

        public ProjectSummary() {}

        public ProjectSummary(Long projectId, String projectName, String description, BigDecimal budget, String status, String currentPhase, Integer progress, long totalDays, long daysRemaining, boolean isDelayed) {
            this.projectId = projectId;
            this.projectName = projectName;
            this.description = description;
            this.budget = budget;
            this.status = status;
            this.currentPhase = currentPhase;
            this.progress = progress;
            this.totalDays = totalDays;
            this.daysRemaining = daysRemaining;
            this.isDelayed = isDelayed;
        }

        public Long getProjectId() {
            return projectId;
        }

        public void setProjectId(Long projectId) {
            this.projectId = projectId;
        }

        public String getProjectName() {
            return projectName;
        }

        public void setProjectName(String projectName) {
            this.projectName = projectName;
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

        public long getTotalDays() {
            return totalDays;
        }

        public void setTotalDays(long totalDays) {
            this.totalDays = totalDays;
        }

        public long getDaysRemaining() {
            return daysRemaining;
        }

        public void setDaysRemaining(long daysRemaining) {
            this.daysRemaining = daysRemaining;
        }

        public boolean isDelayed() {
            return isDelayed;
        }

        public void setDelayed(boolean delayed) {
            isDelayed = delayed;
        }
    }

    public static class ProgressReportItem {
        private Long projectId;
        private String projectName;
        private String status;
        private String currentPhase;
        private Integer progress;

        public ProgressReportItem() {}

        public ProgressReportItem(Long projectId, String projectName, String status, String currentPhase, Integer progress) {
            this.projectId = projectId;
            this.projectName = projectName;
            this.status = status;
            this.currentPhase = currentPhase;
            this.progress = progress;
        }

        public Long getProjectId() {
            return projectId;
        }

        public void setProjectId(Long projectId) {
            this.projectId = projectId;
        }

        public String getProjectName() {
            return projectName;
        }

        public void setProjectName(String projectName) {
            this.projectName = projectName;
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
    }

    public static class BudgetReportItem {
        private Long projectId;
        private String projectName;
        private BigDecimal budget;
        private String status;

        public BudgetReportItem() {}

        public BudgetReportItem(Long projectId, String projectName, BigDecimal budget, String status) {
            this.projectId = projectId;
            this.projectName = projectName;
            this.budget = budget;
            this.status = status;
        }

        public Long getProjectId() {
            return projectId;
        }

        public void setProjectId(Long projectId) {
            this.projectId = projectId;
        }

        public String getProjectName() {
            return projectName;
        }

        public void setProjectName(String projectName) {
            this.projectName = projectName;
        }

        public BigDecimal getBudget() {
            return budget;
        }

        public void setBudget(BigDecimal budget) {
            this.budget = budget;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }
    }

    public static class BudgetStats {
        private BigDecimal totalBudget;
        private BigDecimal averageBudget;
        private BigDecimal maxBudget;
        private BigDecimal minBudget;
        private long totalProjects;

        public BudgetStats() {}

        public BudgetStats(BigDecimal totalBudget, BigDecimal averageBudget, BigDecimal maxBudget, BigDecimal minBudget, long totalProjects) {
            this.totalBudget = totalBudget;
            this.averageBudget = averageBudget;
            this.maxBudget = maxBudget;
            this.minBudget = minBudget;
            this.totalProjects = totalProjects;
        }

        public BigDecimal getTotalBudget() {
            return totalBudget;
        }

        public void setTotalBudget(BigDecimal totalBudget) {
            this.totalBudget = totalBudget;
        }

        public BigDecimal getAverageBudget() {
            return averageBudget;
        }

        public void setAverageBudget(BigDecimal averageBudget) {
            this.averageBudget = averageBudget;
        }

        public BigDecimal getMaxBudget() {
            return maxBudget;
        }

        public void setMaxBudget(BigDecimal maxBudget) {
            this.maxBudget = maxBudget;
        }

        public BigDecimal getMinBudget() {
            return minBudget;
        }

        public void setMinBudget(BigDecimal minBudget) {
            this.minBudget = minBudget;
        }

        public long getTotalProjects() {
            return totalProjects;
        }

        public void setTotalProjects(long totalProjects) {
            this.totalProjects = totalProjects;
        }
    }

    public static class BudgetReport {
        private List<BudgetReportItem> items;
        private BudgetStats stats;

        public BudgetReport() {}

        public BudgetReport(List<BudgetReportItem> items, BudgetStats stats) {
            this.items = items;
            this.stats = stats;
        }

        public List<BudgetReportItem> getItems() {
            return items;
        }

        public void setItems(List<BudgetReportItem> items) {
            this.items = items;
        }

        public BudgetStats getStats() {
            return stats;
        }

        public void setStats(BudgetStats stats) {
            this.stats = stats;
        }
    }
}
