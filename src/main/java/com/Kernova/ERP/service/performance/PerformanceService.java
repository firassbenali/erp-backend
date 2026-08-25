package com.Kernova.ERP.service.performance;

import com.Kernova.ERP.domain.model.Employee;
import com.Kernova.ERP.domain.model.PageResult;
import com.Kernova.ERP.domain.model.PerformanceCriterion;
import com.Kernova.ERP.domain.model.PerformanceEvaluation;
import com.Kernova.ERP.domain.model.PerformanceReview;
import com.Kernova.ERP.domain.model.PerformanceStatus;
import com.Kernova.ERP.domain.model.ReviewFilter;
import com.Kernova.ERP.domain.repository.EmployeeRepository;
import com.Kernova.ERP.domain.repository.PerformanceCriterionRepository;
import com.Kernova.ERP.domain.repository.PerformanceReviewRepository;
import com.Kernova.ERP.domain.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class PerformanceService {

    private static final String ROLE_ADMIN = "ROLE_ADMIN";
    private static final int TOP_LIMIT = 5;

    private final PerformanceReviewRepository reviewRepository;
    private final PerformanceCriterionRepository criterionRepository;
    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;

    public PerformanceService(
            PerformanceReviewRepository reviewRepository,
            PerformanceCriterionRepository criterionRepository,
            EmployeeRepository employeeRepository,
            UserRepository userRepository) {
        this.reviewRepository = reviewRepository;
        this.criterionRepository = criterionRepository;
        this.employeeRepository = employeeRepository;
        this.userRepository = userRepository;
    }

    // ==================== Criteria ====================

    @Transactional(readOnly = true)
    public List<PerformanceCriterion> getCriteria(boolean activeOnly) {
        return activeOnly ? criterionRepository.findAllActive() : criterionRepository.findAll();
    }

    public PerformanceCriterion createCriterion(String name, String description, Double weight, boolean active) {
        validateCriterion(name, weight);
        if (criterionRepository.existsByName(name.trim())) {
            throw new IllegalArgumentException("Criterion name already in use: " + name);
        }
        return criterionRepository.save(new PerformanceCriterion(null, name.trim(), trimOrNull(description), weight, active));
    }

    public PerformanceCriterion updateCriterion(Long id, String name, String description, Double weight, boolean active) {
        validateCriterion(name, weight);
        PerformanceCriterion existing = criterionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Criterion not found with ID: " + id));
        if (!existing.getName().equalsIgnoreCase(name.trim()) && criterionRepository.existsByName(name.trim())) {
            throw new IllegalArgumentException("Criterion name already in use: " + name);
        }
        existing.setName(name.trim());
        existing.setDescription(trimOrNull(description));
        existing.setWeight(weight);
        existing.setActive(active);
        return criterionRepository.save(existing);
    }

    @Transactional
    public void deleteCriterion(Long id) {
        criterionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Criterion not found with ID: " + id));
        try {
            criterionRepository.deleteById(id);
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException("Criterion already in use by evaluations and cannot be deleted");
        }
    }

    private void validateCriterion(String name, Double weight) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Criterion name cannot be null or blank");
        }
        if (weight == null || weight < 0) {
            throw new IllegalArgumentException("Criterion weight cannot be negative");
        }
        if (weight > 10) {
            throw new IllegalArgumentException("Criterion weight must not exceed 10");
        }
    }

    // ==================== Reviews CRUD ====================

    @Transactional
    public PerformanceReview createReview(Authentication authentication, Long employeeId, Long reviewerId,
                                          String reviewPeriod, LocalDate reviewDate, String comments,
                                          String strengths, String improvementAreas,
                                          List<PerformanceEvaluation> evaluations) {
        assertHrManager(authentication);

        requireEmployee(employeeId, "Employee");
        if (reviewerId != null) {
            requireEmployee(reviewerId, "Reviewer");
            if (reviewerId.equals(employeeId)) {
                throw new IllegalArgumentException("Reviewer cannot be the same as the reviewed employee");
            }
        }
        validateReviewFields(reviewPeriod, reviewDate);
        List<PerformanceEvaluation> prepared = prepareEvaluations(evaluations);

        PerformanceReview review = new PerformanceReview();
        review.setEmployeeId(employeeId);
        review.setReviewerId(reviewerId);
        review.setReviewPeriod(reviewPeriod.trim());
        review.setReviewDate(reviewDate);
        review.setStatus(PerformanceStatus.DRAFT);
        review.setComments(normalizeText(comments));
        review.setStrengths(normalizeText(strengths));
        review.setImprovementAreas(normalizeText(improvementAreas));
        review.setEvaluations(prepared);

        double score = computeOverallScore(prepared);
        review.setOverallScore(prepared.isEmpty() ? null : score);
        return reviewRepository.save(review);
    }

    @Transactional
    public PerformanceReview updateReview(Authentication authentication, Long id, Long reviewerId,
                                          String reviewPeriod, LocalDate reviewDate, String comments,
                                          String strengths, String improvementAreas,
                                          List<PerformanceEvaluation> evaluations) {
        assertHrManager(authentication);

        PerformanceReview existing = getEditableReview(id);
        if (reviewerId != null) {
            requireEmployee(reviewerId, "Reviewer");
            if (reviewerId.equals(existing.getEmployeeId())) {
                throw new IllegalArgumentException("Reviewer cannot be the same as the reviewed employee");
            }
        }
        validateReviewFields(reviewPeriod, reviewDate);
        List<PerformanceEvaluation> prepared = prepareEvaluations(evaluations);

        existing.setReviewerId(reviewerId);
        existing.setReviewPeriod(reviewPeriod.trim());
        existing.setReviewDate(reviewDate);
        existing.setComments(normalizeText(comments));
        existing.setStrengths(normalizeText(strengths));
        existing.setImprovementAreas(normalizeText(improvementAreas));
        existing.setEvaluations(prepared);

        existing.setOverallScore(prepared.isEmpty() ? null : computeOverallScore(prepared));
        return reviewRepository.save(existing);
    }

    /**
     * Only DRAFT / IN_PROGRESS reviews can be modified. Completed and approved reviews are locked.
     */
    private PerformanceReview getEditableReview(Long id) {
        PerformanceReview existing = getReviewOrThrow(id);
        if (existing.getStatus() != PerformanceStatus.DRAFT && existing.getStatus() != PerformanceStatus.IN_PROGRESS) {
            throw new AccessDeniedException("Completed or approved reviews cannot be modified");
        }
        return existing;
    }

    @Transactional
    public void deleteReview(Authentication authentication, Long id) {
        assertHrManager(authentication);
        PerformanceReview existing = getReviewOrThrow(id);
        if (existing.getStatus() == PerformanceStatus.APPROVED) {
            throw new AccessDeniedException("Approved reviews cannot be deleted");
        }
        reviewRepository.deleteById(id);
    }

    // ==================== Status transitions ====================

    @Transactional
    public PerformanceReview submitReview(Authentication authentication, Long id) {
        assertHrManager(authentication);

        PerformanceReview review = getReviewOrThrow(id);
        if (!review.getStatus().canTransitionTo(PerformanceStatus.COMPLETED)) {
            throw new IllegalArgumentException(
                    "Cannot submit review in status " + review.getStatus() + ". Allowed transition: DRAFT/IN_PROGRESS -> COMPLETED");
        }
        if (review.getEvaluations().isEmpty()) {
            throw new IllegalArgumentException("A review needs at least one evaluation before submission");
        }
        review.setOverallScore(computeOverallScore(review.getEvaluations()));
        review.setStatus(PerformanceStatus.COMPLETED);
        return reviewRepository.save(review);
    }

    @Transactional
    public PerformanceReview approveReview(Authentication authentication, Long id) {
        assertHrManager(authentication);

        PerformanceReview review = getReviewOrThrow(id);
        if (!review.getStatus().canTransitionTo(PerformanceStatus.APPROVED)) {
            throw new IllegalArgumentException(
                    "Cannot approve review in status " + review.getStatus() + ". Only COMPLETED reviews can be approved");
        }
        review.setStatus(PerformanceStatus.APPROVED);
        return reviewRepository.save(review);
    }

    // ==================== Queries ====================

    @Transactional(readOnly = true)
    public PageResult<PerformanceReview> searchReviews(Authentication authentication, ReviewFilter filter, int page, int size) {
        ReviewFilter effectiveFilter = scopeFilter(authentication, filter);
        return reviewRepository.search(effectiveFilter, page, size);
    }

    private ReviewFilter scopeFilter(Authentication authentication, ReviewFilter filter) {
        if (isAdmin(authentication)) {
            return filter;
        }
        Long currentEmployeeId = resolveCurrentEmployeeId(authentication);
        if (currentEmployeeId == null) {
            return new ReviewFilter(-1L, null, null, null,
                    List.of(PerformanceStatus.COMPLETED), filter != null ? filter.reviewPeriod() : null,
                    filter != null ? filter.dateFrom() : null, filter != null ? filter.dateTo() : null);
        }
        return new ReviewFilter(currentEmployeeId, null, null, null,
                List.of(PerformanceStatus.COMPLETED, PerformanceStatus.APPROVED),
                filter != null ? filter.reviewPeriod() : null,
                filter != null ? filter.dateFrom() : null, filter != null ? filter.dateTo() : null);
    }

    @Transactional(readOnly = true)
    public PerformanceReview getReviewById(Authentication authentication, Long id) {
        PerformanceReview review = getReviewOrThrow(id);
        if (isAdmin(authentication)) {
            return review;
        }
        Long currentEmployeeId = resolveCurrentEmployeeId(authentication);
        boolean own = currentEmployeeId != null && currentEmployeeId.equals(review.getEmployeeId());
        boolean visible = own && (review.getStatus() == PerformanceStatus.COMPLETED
                || review.getStatus() == PerformanceStatus.APPROVED);
        if (!visible) {
            throw new AccessDeniedException("You can only view your own completed evaluations");
        }
        return review;
    }

    @Transactional(readOnly = true)
    public List<PerformanceReview> getEmployeeReviews(Authentication authentication, Long employeeId) {
        Employee employee = requireEmployee(employeeId, "Employee");
        if (isAdmin(authentication)) {
            return reviewRepository.findByEmployeeIdAndStatuses(employeeId,
                    java.util.Arrays.stream(PerformanceStatus.values()).map(Enum::name).toList());
        }
        Long currentUserId = resolveCurrentUserId(authentication);
        if (currentUserId == null || employee.getUser() == null
                || employee.getUser().getId() != currentUserId) {
            throw new AccessDeniedException("Employees can only view their own performance history");
        }
        return reviewRepository.findByEmployeeIdAndStatuses(employeeId,
                List.of(PerformanceStatus.COMPLETED.name(), PerformanceStatus.APPROVED.name()));
    }

    // ==================== Dashboard statistics ====================

    @Transactional(readOnly = true)
    public PerformanceStatsData getStats(Authentication authentication) {
        assertHrManager(authentication);

        List<PerformanceReview> scored = reviewRepository.findByStatuses(
                List.of(PerformanceStatus.COMPLETED.name(), PerformanceStatus.APPROVED.name()));
        long pending = reviewRepository.findByStatuses(
                List.of(PerformanceStatus.DRAFT.name(), PerformanceStatus.IN_PROGRESS.name())).size();

        Map<Long, Employee> employeesById = new LinkedHashMap<>();
        for (Employee employee : employeeRepository.findAll()) {
            employeesById.put(employee.getId(), employee);
        }

        double companyAverage = scored.stream()
                .map(PerformanceReview::getOverallScore)
                .filter(java.util.Objects::nonNull)
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0d);

        // Per-employee averages
        Map<Long, List<Double>> scoresByEmployee = new LinkedHashMap<>();
        Map<String, List<Double>> scoresByDepartment = new LinkedHashMap<>();
        Map<String, YearMonthBucket> trendBuckets = new LinkedHashMap<>();

        DateTimeFormatter monthFormatter = DateTimeFormatter.ofPattern("yyyy-MM");
        for (PerformanceReview review : scored) {
            Double score = review.getOverallScore();
            if (score == null) {
                continue;
            }
            scoresByEmployee.computeIfAbsent(review.getEmployeeId(), k -> new ArrayList<>()).add(score);

            Employee employee = employeesById.get(review.getEmployeeId());
            String deptName = employee != null && employee.getDepartment() != null
                    ? employee.getDepartment().getName() : "Unassigned";
            scoresByDepartment.computeIfAbsent(deptName, k -> new ArrayList<>()).add(score);

            if (review.getReviewDate() != null) {
                String label = yearMonthLabel(review.getReviewDate(), monthFormatter);
                trendBuckets.computeIfAbsent(label, k -> new YearMonthBucket(label)).add(score);
            }
        }

        List<EmployeeScoreEntry> employeeAverages = scoresByEmployee.entrySet().stream()
                .map(entry -> {
                    Employee employee = employeesById.get(entry.getKey());
                    String name = employee != null && employee.getUser() != null
                            ? employee.getUser().getUsername() : ("Employee #" + entry.getKey());
                    return toScoreEntry(entry.getKey(), name, entry.getValue());
                })
                .sorted((a, b) -> Double.compare(b.averageScore(), a.averageScore()))
                .toList();

        List<DepartmentAverageEntry> departmentAverages = scoresByDepartment.entrySet().stream()
                .map(entry -> toDeptAverage(entry.getKey(), entry.getValue()))
                .sorted((a, b) -> Double.compare(b.averageScore(), a.averageScore()))
                .toList();

        List<TrendPoint> trend = trendBuckets.values().stream()
                .sorted((a, b) -> a.label.compareTo(b.label))
                .map(YearMonthBucket::toPoint)
                .toList();

        List<EmployeeScoreEntry> needsImprovement = employeeAverages.stream()
                .filter(entry -> entry.averageScore() < companyAverage)
                .sorted(java.util.Comparator.comparingDouble(EmployeeScoreEntry::averageScore))
                .limit(TOP_LIMIT)
                .toList();

        return new PerformanceStatsData(
                round2(companyAverage),
                scored.size(),
                pending,
                departmentAverages,
                employeeAverages.stream().limit(TOP_LIMIT).toList(),
                needsImprovement,
                trend
        );
    }

    private static class YearMonthBucket {
        final String label;
        final List<Double> scores = new ArrayList<>();

        YearMonthBucket(String label) {
            this.label = label;
        }

        void add(double score) {
            scores.add(score);
        }

        TrendPoint toPoint() {
            double avg = scores.stream().mapToDouble(Double::doubleValue).average().orElse(0d);
            return new TrendPoint(label, round2(avg), scores.size());
        }
    }

    private static class CriterionAggregate {
        private final Long criterionId;
        private final String criterionName;
        private final double weight;
        private final List<Integer> scores = new ArrayList<>();

        CriterionAggregate(Long criterionId, String criterionName, Double weight) {
            this.criterionId = criterionId;
            this.criterionName = criterionName;
            this.weight = weight;
        }

        void add(int score) {
            scores.add(score);
        }

        CriterionBreakdownEntry toEntry() {
            double avg = scores.stream().mapToInt(Integer::intValue).average().orElse(0d);
            return new CriterionBreakdownEntry(criterionId, criterionName, weight, round2(avg), scores.size());
        }
    }

    private String yearMonthLabel(LocalDate date, DateTimeFormatter formatter) {
        return formatter.format(date.withDayOfMonth(1));
    }

    // ==================== Employee performance summary ====================

    @Transactional(readOnly = true)
    public EmployeePerformanceData getEmployeePerformance(Authentication authentication, Long employeeId) {
        Employee employee = requireEmployee(employeeId, "Employee");
        if (!isAdmin(authentication)) {
            Long currentUserId = resolveCurrentUserId(authentication);
            if (currentUserId == null || employee.getUser() == null
                    || employee.getUser().getId() != currentUserId) {
                throw new AccessDeniedException("Employees can only view their own performance history");
            }
        }
        List<PerformanceReview> reviews =
                reviewRepository.findByEmployeeIdAndStatuses(employeeId,
                        List.of(PerformanceStatus.COMPLETED.name(), PerformanceStatus.APPROVED.name()));

        List<Double> scores = reviews.stream()
                .map(PerformanceReview::getOverallScore)
                .filter(java.util.Objects::nonNull)
                .toList();
        Double average = scores.isEmpty() ? null : round2(scores.stream().mapToDouble(Double::doubleValue).average().orElse(0d));
        Double lastScore = scores.isEmpty() ? null : scores.get(scores.size() - 1);

        Map<Long, CriterionAggregate> aggregates = new LinkedHashMap<>();
        for (PerformanceReview review : reviews) {
            for (PerformanceEvaluation evaluation : review.getEvaluations()) {
                if (evaluation.getScore() == null) {
                    continue;
                }
                aggregates.computeIfAbsent(evaluation.getCriterionId(), k ->
                        new CriterionAggregate(k, evaluation.getCriterionName(),
                                evaluation.getCriterionWeight() != null ? evaluation.getCriterionWeight() : 1d))
                        .add(evaluation.getScore());
            }
        }
        List<CriterionBreakdownEntry> breakdown = aggregates.values().stream()
                .map(CriterionAggregate::toEntry)
                .sorted((a, b) -> Double.compare(b.averageScore(), a.averageScore()))
                .toList();

        return new EmployeePerformanceData(employeeId, average, lastScore, reviews.size(), breakdown, reviews);
    }

    // ==================== Helpers ====================

    public boolean isAdmin(Authentication authentication) {
        if (authentication == null) {
            return false;
        }
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            if (ROLE_ADMIN.equalsIgnoreCase(authority.getAuthority())) {
                return true;
            }
        }
        return false;
    }

    private void assertHrManager(Authentication authentication) {
        if (!isAdmin(authentication)) {
            throw new AccessDeniedException("Only HR managers can manage performance reviews");
        }
    }

    private Long resolveCurrentUserId(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            return null;
        }
        return userRepository.findByEmail(authentication.getName())
                .map(user -> user.getId())
                .orElse(null);
    }

    private Long resolveCurrentEmployeeId(Authentication authentication) {
        Long userId = resolveCurrentUserId(authentication);
        if (userId == null) {
            return null;
        }
        return employeeRepository.findByUserId(userId).map(Employee::getId).orElse(null);
    }

    private Employee requireEmployee(Long employeeId, String label) {
        if (employeeId == null) {
            throw new IllegalArgumentException(label + " ID cannot be null");
        }
        return employeeRepository.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException(label + " not found with ID: " + employeeId));
    }

    private PerformanceReview getReviewOrThrow(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Review ID cannot be null");
        }
        return reviewRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Review not found with ID: " + id));
    }

    private void validateReviewFields(String reviewPeriod, LocalDate reviewDate) {
        if (reviewPeriod == null || reviewPeriod.isBlank()) {
            throw new IllegalArgumentException("Review period cannot be null or blank");
        }
        if (reviewPeriod.length() > 50) {
            throw new IllegalArgumentException("Review period must not exceed 50 characters");
        }
        if (reviewDate == null) {
            throw new IllegalArgumentException("Review date cannot be null");
        }
        if (reviewDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Review date cannot be in the future");
        }
    }

    private List<PerformanceEvaluation> prepareEvaluations(List<PerformanceEvaluation> evaluations) {
        if (evaluations == null) {
            return List.of();
        }
        Set<Long> seenCriteria = new HashSet<>();
        List<PerformanceEvaluation> prepared = new ArrayList<>();
        for (PerformanceEvaluation evaluation : evaluations) {
            if (evaluation == null || evaluation.getScore() == null) {
                throw new IllegalArgumentException("Evaluation score cannot be null");
            }
            PerformanceCriterion criterion = criterionRepository.findById(evaluation.getCriterionId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Criterion not found with ID: " + evaluation.getCriterionId()));
            if (!criterion.isActive()) {
                throw new IllegalArgumentException("Criterion '" + criterion.getName() + "' is not active");
            }
            if (!seenCriteria.add(criterion.getId())) {
                throw new IllegalArgumentException("Duplicate evaluation for criterion '" + criterion.getName() + "'");
            }
            PerformanceScoreCalculator.validateScore(evaluation.getScore(), criterion.getName());

            PerformanceEvaluation copy = new PerformanceEvaluation(
                    null, criterion.getId(), evaluation.getScore(), trimOrNull(evaluation.getComment()));
            copy.setCriterionName(criterion.getName());
            copy.setCriterionWeight(criterion.getWeight());
            prepared.add(copy);
        }
        return prepared;
    }

    private double computeOverallScore(List<PerformanceEvaluation> evaluations) {
        return PerformanceScoreCalculator.calculate(evaluations);
    }

    private static String normalizeText(String text) {
        if (text == null) {
            return null;
        }
        String trimmed = text.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private static String trimOrNull(String text) {
        return normalizeText(text);
    }

    private static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    // Simple data carriers used between service and controller layer.

    private EmployeeScoreEntry toScoreEntry(Long employeeId, String name, List<Double> scores) {
        double avg = scores.stream().mapToDouble(Double::doubleValue).average().orElse(0d);
        return new EmployeeScoreEntry(employeeId, name, round2(avg), scores.size());
    }

    private DepartmentAverageEntry toDeptAverage(String deptName, List<Double> scores) {
        double avg = scores.stream().mapToDouble(Double::doubleValue).average().orElse(0d);
        return new DepartmentAverageEntry(deptName, round2(avg), scores.size());
    }

    public record EmployeeScoreEntry(Long employeeId, String employeeName, Double averageScore, long reviewCount) {}
    public record DepartmentAverageEntry(String departmentName, Double averageScore, long reviewCount) {}
    public record TrendPoint(String periodLabel, Double averageScore, long reviewCount) {}
    public record CriterionBreakdownEntry(Long criterionId, String criterionName, Double weight,
                                          Double averageScore, long evaluationCount) {}

    public record PerformanceStatsData(
            Double companyAverageScore,
            long completedReviews,
            long pendingReviews,
            List<DepartmentAverageEntry> departmentAverages,
            List<EmployeeScoreEntry> topPerformers,
            List<EmployeeScoreEntry> needsImprovement,
            List<TrendPoint> trend
    ) {}

    public record EmployeePerformanceData(
            Long employeeId,
            Double averageScore,
            Double lastScore,
            long reviewCount,
            List<CriterionBreakdownEntry> criterionBreakdown,
            List<PerformanceReview> reviews
    ) {}
}
