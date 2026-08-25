package com.Kernova.ERP.persistance.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "performance_evaluations", uniqueConstraints = @UniqueConstraint(columnNames = {"review_id", "criterion_id"}))
public class PerformanceEvaluationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "review_id", nullable = false)
    private PerformanceReviewEntity performanceReview;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "criterion_id", nullable = false)
    private PerformanceCriterionEntity criterion;

    @Column(name = "score", nullable = false)
    private Integer score;

    @Column(name = "comment", length = 500)
    private String comment;

    public PerformanceEvaluationEntity() {
    }

    public PerformanceEvaluationEntity(PerformanceReviewEntity performanceReview, PerformanceCriterionEntity criterion, Integer score, String comment) {
        this.performanceReview = performanceReview;
        this.criterion = criterion;
        this.score = score;
        this.comment = comment;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public PerformanceReviewEntity getPerformanceReview() {
        return performanceReview;
    }

    public void setPerformanceReview(PerformanceReviewEntity performanceReview) {
        this.performanceReview = performanceReview;
    }

    public PerformanceCriterionEntity getCriterion() {
        return criterion;
    }

    public void setCriterion(PerformanceCriterionEntity criterion) {
        this.criterion = criterion;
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
