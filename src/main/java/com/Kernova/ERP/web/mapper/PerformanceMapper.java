package com.Kernova.ERP.web.mapper;

import com.Kernova.ERP.domain.model.PerformanceReview;
import com.Kernova.ERP.persistance.entity.EmployeeEntity;
import com.Kernova.ERP.persistance.entity.PerformanceCriterionEntity;
import com.Kernova.ERP.persistance.entity.PerformanceEvaluationEntity;
import com.Kernova.ERP.persistance.entity.PerformanceReviewEntity;
import com.Kernova.ERP.web.dto.response.PerformanceCriterionResponse;
import com.Kernova.ERP.web.dto.response.PerformanceEvaluationResponse;
import com.Kernova.ERP.web.dto.response.PerformanceReviewResponse;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class PerformanceMapper {

    public PerformanceReviewResponse toDto(PerformanceReview review) {
        if (review == null) {
            return null;
        }
        List<PerformanceEvaluationResponse> evaluationDtos = new ArrayList<>();
        if (review.getEvaluations() != null) {
            review.getEvaluations().forEach(e -> evaluationDtos.add(toEvaluationDto(e)));
        }
        return new PerformanceReviewResponse(
                review.getId(),
                review.getEmployeeId(),
                review.getEmployeeName(),
                review.getReviewerId(),
                review.getReviewerName(),
                review.getReviewPeriod(),
                review.getReviewDate(),
                review.getStatus() != null ? review.getStatus().name() : null,
                review.getOverallScore(),
                review.getComments(),
                review.getStrengths(),
                review.getImprovementAreas(),
                review.getCreatedAt(),
                review.getUpdatedAt(),
                evaluationDtos
        );
    }

    public PerformanceEvaluationResponse toEvaluationDto(com.Kernova.ERP.domain.model.PerformanceEvaluation evaluation) {
        if (evaluation == null) {
            return null;
        }
        return new PerformanceEvaluationResponse(
                evaluation.getId(),
                evaluation.getPerformanceReviewId(),
                evaluation.getCriterionId(),
                evaluation.getCriterionName(),
                evaluation.getCriterionWeight(),
                evaluation.getScore(),
                evaluation.getComment()
        );
    }

    public PerformanceCriterionResponse toCriterionDto(com.Kernova.ERP.domain.model.PerformanceCriterion criterion) {
        if (criterion == null) {
            return null;
        }
        return new PerformanceCriterionResponse(
                criterion.getId(),
                criterion.getName(),
                criterion.getDescription(),
                criterion.getWeight(),
                criterion.isActive()
        );
    }

    /**
     * Full mapping including evaluations, used when loading a single review.
     */
    public PerformanceReview toDomain(PerformanceReviewEntity entity) {
        if (entity == null) {
            return null;
        }
        PerformanceReview review = new PerformanceReview();
        review.setId(entity.getId());
        applyRelations(review, entity);
        review.setComments(entity.getComments());
        review.setStrengths(entity.getStrengths());
        review.setImprovementAreas(entity.getImprovementAreas());
        review.setCreatedAt(entity.getCreatedAt());
        review.setUpdatedAt(entity.getUpdatedAt());

        List<com.Kernova.ERP.domain.model.PerformanceEvaluation> evaluations = new ArrayList<>();
        for (PerformanceEvaluationEntity evaluationEntity : entity.getEvaluations()) {
            evaluations.add(toEvaluationDomain(evaluationEntity));
        }
        review.setEvaluations(evaluations);
        return review;
    }

    /**
     * Lightweight mapping without evaluations, used for lists and statistics.
     */
    public PerformanceReview toSummary(PerformanceReviewEntity entity) {
        if (entity == null) {
            return null;
        }
        PerformanceReview review = new PerformanceReview();
        review.setId(entity.getId());
        applyRelations(review, entity);
        review.setComments(entity.getComments());
        review.setStrengths(entity.getStrengths());
        review.setImprovementAreas(entity.getImprovementAreas());
        review.setCreatedAt(entity.getCreatedAt());
        review.setUpdatedAt(entity.getUpdatedAt());
        return review;
    }

    private void applyRelations(PerformanceReview review, PerformanceReviewEntity entity) {
        review.setStatus(entity.getStatus() != null ? com.Kernova.ERP.domain.model.PerformanceStatus.valueOf(entity.getStatus()) : null);
        review.setReviewPeriod(entity.getReviewPeriod());
        review.setReviewDate(entity.getReviewDate());
        review.setOverallScore(entity.getOverallScore());

        EmployeeEntity employee = entity.getEmployee();
        if (employee != null) {
            review.setEmployeeId(employee.getId());
            review.setEmployeeName(employee.getUser() != null ? employee.getUser().getUsername() : null);
        }
        EmployeeEntity reviewer = entity.getReviewer();
        if (reviewer != null) {
            review.setReviewerId(reviewer.getId());
            review.setReviewerName(reviewer.getUser() != null ? reviewer.getUser().getUsername() : null);
        }
    }

    private com.Kernova.ERP.domain.model.PerformanceEvaluation toEvaluationDomain(PerformanceEvaluationEntity entity) {
        com.Kernova.ERP.domain.model.PerformanceEvaluation evaluation =
                new com.Kernova.ERP.domain.model.PerformanceEvaluation();
        evaluation.setId(entity.getId());
        evaluation.setPerformanceReviewId(
                entity.getPerformanceReview() != null ? entity.getPerformanceReview().getId() : null);

        PerformanceCriterionEntity criterion = entity.getCriterion();
        if (criterion != null) {
            evaluation.setCriterionId(criterion.getId());
            evaluation.setCriterionName(criterion.getName());
            evaluation.setCriterionWeight(criterion.getWeight());
        }
        evaluation.setScore(entity.getScore());
        evaluation.setComment(entity.getComment());
        return evaluation;
    }
}
