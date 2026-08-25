package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.domain.model.PageResult;
import com.Kernova.ERP.domain.model.PerformanceEvaluation;
import com.Kernova.ERP.domain.model.PerformanceReview;
import com.Kernova.ERP.domain.model.ReviewFilter;
import com.Kernova.ERP.domain.repository.PerformanceReviewRepository;
import com.Kernova.ERP.persistance.entity.EmployeeEntity;
import com.Kernova.ERP.persistance.entity.PerformanceCriterionEntity;
import com.Kernova.ERP.persistance.entity.PerformanceEvaluationEntity;
import com.Kernova.ERP.persistance.entity.PerformanceReviewEntity;
import com.Kernova.ERP.web.mapper.PerformanceMapper;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class PerformanceReviewRepositoryImpl implements PerformanceReviewRepository {

    private final PerformanceReviewJpaRepository reviewJpaRepository;
    private final EmployeeJpaRepository employeeJpaRepository;
    private final PerformanceCriterionJpaRepository criterionJpaRepository;
    private final PerformanceMapper performanceMapper;

    public PerformanceReviewRepositoryImpl(
            PerformanceReviewJpaRepository reviewJpaRepository,
            EmployeeJpaRepository employeeJpaRepository,
            PerformanceCriterionJpaRepository criterionJpaRepository,
            PerformanceMapper performanceMapper) {
        this.reviewJpaRepository = reviewJpaRepository;
        this.employeeJpaRepository = employeeJpaRepository;
        this.criterionJpaRepository = criterionJpaRepository;
        this.performanceMapper = performanceMapper;
    }

    @Override
    public PerformanceReview save(PerformanceReview review) {
        PerformanceReviewEntity entity;
        if (review.getId() != null) {
            entity = reviewJpaRepository.findById(review.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Review not found with ID: " + review.getId()));
        } else {
            entity = new PerformanceReviewEntity();
        }

        EmployeeEntity employeeEntity = employeeJpaRepository.findById(review.getEmployeeId())
                .orElseThrow(() -> new IllegalArgumentException("Employee not found with ID: " + review.getEmployeeId()));
        entity.setEmployee(employeeEntity);

        if (review.getReviewerId() != null) {
            EmployeeEntity reviewerEntity = employeeJpaRepository.findById(review.getReviewerId())
                    .orElseThrow(() -> new IllegalArgumentException("Employee not found with ID: " + review.getReviewerId()));
            entity.setReviewer(reviewerEntity);
        } else {
            entity.setReviewer(null);
        }

        entity.setReviewPeriod(review.getReviewPeriod());
        entity.setReviewDate(review.getReviewDate());
        if (review.getStatus() != null) {
            entity.setStatus(review.getStatus().name());
        }
        entity.setComments(review.getComments());
        entity.setStrengths(review.getStrengths());
        entity.setImprovementAreas(review.getImprovementAreas());

        syncEvaluations(entity, review.getEvaluations());

        PerformanceReviewEntity saved = reviewJpaRepository.save(entity);
        return performanceMapper.toDomain(saved);
    }

    private void syncEvaluations(PerformanceReviewEntity entity, List<PerformanceEvaluation> evaluations) {
        entity.getEvaluations().clear();
        if (evaluations == null) {
            return;
        }
        for (PerformanceEvaluation evaluation : evaluations) {
            if (evaluation == null || evaluation.getScore() == null) {
                continue;
            }
            PerformanceCriterionEntity criterionEntity = criterionJpaRepository.findById(evaluation.getCriterionId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Criterion not found with ID: " + evaluation.getCriterionId()));
            entity.getEvaluations().add(new PerformanceEvaluationEntity(
                    entity,
                    criterionEntity,
                    evaluation.getScore(),
                    evaluation.getComment()
            ));
        }
    }

    @Override
    public Optional<PerformanceReview> findById(Long id) {
        return reviewJpaRepository.findById(id).map(performanceMapper::toDomain);
    }

    @Override
    public PageResult<PerformanceReview> search(ReviewFilter filter, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page - 1, 0), Math.max(size, 1),
                Sort.by(Sort.Direction.DESC, "reviewDate").and(Sort.by(Sort.Direction.DESC, "id")));

        Specification<PerformanceReviewEntity> spec = buildSpecification(filter);
        Page<PerformanceReviewEntity> result = reviewJpaRepository.findAll(spec, pageable);

        List<PerformanceReview> content = result.getContent()
                .stream()
                .map(performanceMapper::toSummary)
                .toList();
        return new PageResult<>(content, page, size, result.getTotalElements(), result.getTotalPages());
    }

    private Specification<PerformanceReviewEntity> buildSpecification(ReviewFilter filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (filter != null) {
                if (filter.employeeId() != null) {
                    predicates.add(cb.equal(root.get("employee").get("id"), filter.employeeId()));
                }
                if (filter.reviewerId() != null) {
                    predicates.add(cb.equal(root.get("reviewer").get("id"), filter.reviewerId()));
                }
                if (filter.statuses() != null && !filter.statuses().isEmpty()) {
                    List<String> statusNames = filter.statuses().stream().map(Enum::name).toList();
                    predicates.add(root.get("status").in(statusNames));
                }
                if (filter.reviewPeriod() != null && !filter.reviewPeriod().isBlank()) {
                    predicates.add(cb.equal(cb.lower(root.get("reviewPeriod")),
                            filter.reviewPeriod().trim().toLowerCase()));
                }
                if (filter.dateFrom() != null) {
                    predicates.add(cb.greaterThanOrEqualTo(root.get("reviewDate"), filter.dateFrom()));
                }
                if (filter.dateTo() != null) {
                    predicates.add(cb.lessThanOrEqualTo(root.get("reviewDate"), filter.dateTo()));
                }
                if (filter.departmentId() != null) {
                    predicates.add(cb.equal(root.get("employee").get("department").get("id"), filter.departmentId()));
                }
                if (filter.positionId() != null) {
                    predicates.add(cb.equal(root.get("employee").get("position").get("id"), filter.positionId()));
                }
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    @Override
    public List<PerformanceReview> findByEmployeeIdAndStatuses(Long employeeId, List<String> statuses) {
        return reviewJpaRepository.findByEmployeeIdAndStatusInOrderByReviewDateDesc(employeeId, statuses)
                .stream()
                .map(performanceMapper::toSummary)
                .toList();
    }

    @Override
    public List<PerformanceReview> findByStatuses(List<String> statuses) {
        return reviewJpaRepository.findByStatusInOrderByReviewDateAsc(statuses)
                .stream()
                .map(performanceMapper::toSummary)
                .toList();
    }

    @Override
    public void deleteById(Long id) {
        reviewJpaRepository.deleteById(id);
    }
}
