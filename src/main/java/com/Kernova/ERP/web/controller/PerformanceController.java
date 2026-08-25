package com.Kernova.ERP.web.controller;

import com.Kernova.ERP.domain.model.Employee;
import com.Kernova.ERP.domain.model.PageResult;
import com.Kernova.ERP.domain.model.PerformanceEvaluation;
import com.Kernova.ERP.domain.model.PerformanceReview;
import com.Kernova.ERP.domain.model.PerformanceStatus;
import com.Kernova.ERP.domain.model.ReviewFilter;
import com.Kernova.ERP.service.performance.PerformanceService;
import com.Kernova.ERP.web.dto.request.CreatePerformanceReviewRequest;
import com.Kernova.ERP.web.dto.request.PerformanceEvaluationRequest;
import com.Kernova.ERP.web.dto.request.SavePerformanceCriterionRequest;
import com.Kernova.ERP.web.dto.request.UpdatePerformanceReviewRequest;
import com.Kernova.ERP.web.dto.response.EmployeePerformanceSummaryResponse;
import com.Kernova.ERP.web.dto.response.PageResponse;
import com.Kernova.ERP.web.dto.response.PerformanceCriterionResponse;
import com.Kernova.ERP.web.dto.response.PerformanceReviewResponse;
import com.Kernova.ERP.web.dto.response.PerformanceStatsResponse;
import com.Kernova.ERP.web.mapper.PerformanceMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
public class PerformanceController {

    private final PerformanceService performanceService;
    private final PerformanceMapper performanceMapper;

    public PerformanceController(PerformanceService performanceService, PerformanceMapper performanceMapper) {
        this.performanceService = performanceService;
        this.performanceMapper = performanceMapper;
    }

    // ==================== Reviews ====================

    @PostMapping("/performance-reviews")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PerformanceReviewResponse> create(
            Authentication authentication,
            @Valid @RequestBody CreatePerformanceReviewRequest request) {
        PerformanceReview created = performanceService.createReview(
                authentication,
                request.getEmployeeId(),
                request.getReviewerId(),
                request.getReviewPeriod(),
                request.getReviewDate(),
                request.getComments(),
                request.getStrengths(),
                request.getImprovementAreas(),
                toEvaluations(request.getEvaluations())
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(performanceMapper.toDto(created));
    }

    @GetMapping("/performance-reviews")
    public ResponseEntity<PageResponse<PerformanceReviewResponse>> search(
            Authentication authentication,
            @RequestParam(required = false) Long employeeId,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) Long positionId,
            @RequestParam(required = false) Long reviewerId,
            @RequestParam(name = "status", required = false) List<String> status,
            @RequestParam(required = false) String period,
            @RequestParam(name = "dateFrom", required = false) LocalDate dateFrom,
            @RequestParam(name = "dateTo", required = false) LocalDate dateTo,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {

        ReviewFilter filter = new ReviewFilter(employeeId, departmentId, positionId, reviewerId,
                parseStatuses(status), period, dateFrom, dateTo);
        PageResult<PerformanceReview> result = performanceService.searchReviews(authentication, filter, page, size);
        List<PerformanceReviewResponse> content = result.content()
                .stream()
                .map(performanceMapper::toDto)
                .toList();
        return ResponseEntity.ok(new PageResponse<>(content, result.page(), result.size(),
                result.totalElements(), result.totalPages()));
    }

    @GetMapping("/performance-reviews/{id}")
    public ResponseEntity<PerformanceReviewResponse> getById(Authentication authentication, @PathVariable Long id) {
        PerformanceReview review = performanceService.getReviewById(authentication, id);
        return ResponseEntity.ok(performanceMapper.toDto(review));
    }

    @GetMapping("/performance-reviews/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PerformanceStatsResponse> getStats(Authentication authentication) {
        PerformanceService.PerformanceStatsData data = performanceService.getStats(authentication);
        return ResponseEntity.ok(toStatsResponse(data));
    }

    @PutMapping("/performance-reviews/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PerformanceReviewResponse> update(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody UpdatePerformanceReviewRequest request) {
        PerformanceReview updated = performanceService.updateReview(
                authentication,
                id,
                request.getReviewerId(),
                request.getReviewPeriod(),
                request.getReviewDate(),
                request.getComments(),
                request.getStrengths(),
                request.getImprovementAreas(),
                toEvaluations(request.getEvaluations())
        );
        return ResponseEntity.ok(performanceMapper.toDto(updated));
    }

    @DeleteMapping("/performance-reviews/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(Authentication authentication, @PathVariable Long id) {
        performanceService.deleteReview(authentication, id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/performance-reviews/{id}/submit")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PerformanceReviewResponse> submit(Authentication authentication, @PathVariable Long id) {
        PerformanceReview review = performanceService.submitReview(authentication, id);
        return ResponseEntity.ok(performanceMapper.toDto(review));
    }

    @PostMapping("/performance-reviews/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PerformanceReviewResponse> approve(Authentication authentication, @PathVariable Long id) {
        PerformanceReview review = performanceService.approveReview(authentication, id);
        return ResponseEntity.ok(performanceMapper.toDto(review));
    }

    // ==================== Employee performance history ====================

    @GetMapping("/employees/{employeeId}/performance")
    public ResponseEntity<EmployeePerformanceSummaryResponse> getEmployeePerformance(
            Authentication authentication,
            @PathVariable Long employeeId) {
        PerformanceService.EmployeePerformanceData data =
                performanceService.getEmployeePerformance(authentication, employeeId);

        EmployeePerformanceSummaryResponse response = new EmployeePerformanceSummaryResponse();
        response.setEmployeeId(data.employeeId());
        response.setAverageScore(data.averageScore());
        response.setLastScore(data.lastScore());
        response.setReviewCount(data.reviewCount());
        response.setCriterionBreakdown(data.criterionBreakdown().stream()
                .map(entry -> new EmployeePerformanceSummaryResponse.CriterionBreakdown(
                        entry.criterionId(), entry.criterionName(), entry.weight(),
                        entry.averageScore(), entry.evaluationCount()))
                .toList());
        response.setReviews(data.reviews().stream()
                .map(performanceMapper::toDto)
                .toList());
        return ResponseEntity.ok(response);
    }

    private PerformanceStatsResponse toStatsResponse(PerformanceService.PerformanceStatsData data) {
        return new PerformanceStatsResponse(
                data.companyAverageScore(),
                data.completedReviews(),
                data.pendingReviews(),
                data.departmentAverages().stream()
                        .map(entry -> new PerformanceStatsResponse.DepartmentAverage(
                                null, entry.departmentName(), entry.averageScore(), entry.reviewCount()))
                        .toList(),
                data.topPerformers().stream()
                        .map(this::toEmployeeScore)
                        .toList(),
                data.needsImprovement().stream()
                        .map(this::toEmployeeScore)
                        .toList(),
                data.trend().stream()
                        .map(point -> new PerformanceStatsResponse.PeriodTrendPoint(
                                point.periodLabel(), point.averageScore(), point.reviewCount()))
                        .toList()
        );
    }

    private PerformanceStatsResponse.EmployeeScore toEmployeeScore(PerformanceService.EmployeeScoreEntry entry) {
        return new PerformanceStatsResponse.EmployeeScore(
                entry.employeeId(), entry.employeeName(), entry.averageScore(), entry.reviewCount());
    }

    private List<PerformanceEvaluation> toEvaluations(List<PerformanceEvaluationRequest> requests) {
        if (requests == null) {
            return List.of();
        }
        return requests.stream()
                .map(request -> new PerformanceEvaluation(
                        null, request.getCriterionId(), request.getScore(), request.getComment()))
                .toList();
    }

    private List<PerformanceStatus> parseStatuses(List<String> statuses) {
        if (statuses == null || statuses.isEmpty()) {
            return List.of();
        }
        try {
            return statuses.stream().map(s -> PerformanceStatus.valueOf(s.trim().toUpperCase())).toList();
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Unknown review status. Allowed values: DRAFT, IN_PROGRESS, COMPLETED, APPROVED");
        }
    }
}
