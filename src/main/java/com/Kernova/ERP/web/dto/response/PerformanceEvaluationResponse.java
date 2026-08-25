package com.Kernova.ERP.web.dto.response;

public class PerformanceEvaluationResponse {

    private Long id;
    private Long performanceReviewId;
    private Long criterionId;
    private String criterionName;
    private Double criterionWeight;
    private Integer score;
    private String comment;

    public PerformanceEvaluationResponse() {
    }

    public PerformanceEvaluationResponse(Long id, Long performanceReviewId, Long criterionId,
                                         String criterionName, Double criterionWeight,
                                         Integer score, String comment) {
        this.id = id;
        this.performanceReviewId = performanceReviewId;
        this.criterionId = criterionId;
        this.criterionName = criterionName;
        this.criterionWeight = criterionWeight;
        this.score = score;
        this.comment = comment;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getPerformanceReviewId() {
        return performanceReviewId;
    }

    public void setPerformanceReviewId(Long performanceReviewId) {
        this.performanceReviewId = performanceReviewId;
    }

    public Long getCriterionId() {
        return criterionId;
    }

    public void setCriterionId(Long criterionId) {
        this.criterionId = criterionId;
    }

    public String getCriterionName() {
        return criterionName;
    }

    public void setCriterionName(String criterionName) {
        this.criterionName = criterionName;
    }

    public Double getCriterionWeight() {
        return criterionWeight;
    }

    public void setCriterionWeight(Double criterionWeight) {
        this.criterionWeight = criterionWeight;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
