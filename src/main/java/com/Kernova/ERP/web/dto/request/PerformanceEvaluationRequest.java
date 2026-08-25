package com.Kernova.ERP.web.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class PerformanceEvaluationRequest {

    @NotNull(message = "Criterion ID is required")
    private Long criterionId;

    @NotNull(message = "Score is required")
    @Min(value = 0, message = "Score must be at least 0")
    @Max(value = 100, message = "Score must not exceed 100")
    private Integer score;

    @Size(max = 500, message = "Evaluation comment must not exceed 500 characters")
    private String comment;

    public PerformanceEvaluationRequest() {
    }

    public PerformanceEvaluationRequest(Long criterionId, Integer score, String comment) {
        this.criterionId = criterionId;
        this.score = score;
        this.comment = comment;
    }

    public Long getCriterionId() {
        return criterionId;
    }

    public void setCriterionId(Long criterionId) {
        this.criterionId = criterionId;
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
