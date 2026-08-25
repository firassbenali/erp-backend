package com.Kernova.ERP.service.performance;

import com.Kernova.ERP.domain.model.Department;
import com.Kernova.ERP.domain.model.Employee;
import com.Kernova.ERP.domain.model.PageResult;
import com.Kernova.ERP.domain.model.PerformanceCriterion;
import com.Kernova.ERP.domain.model.PerformanceEvaluation;
import com.Kernova.ERP.domain.model.PerformanceReview;
import com.Kernova.ERP.domain.model.PerformanceStatus;
import com.Kernova.ERP.domain.model.ReviewFilter;
import com.Kernova.ERP.domain.model.User;
import com.Kernova.ERP.domain.repository.EmployeeRepository;
import com.Kernova.ERP.domain.repository.PerformanceCriterionRepository;
import com.Kernova.ERP.domain.repository.PerformanceReviewRepository;
import com.Kernova.ERP.domain.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PerformanceServiceTest {

    @Mock
    private PerformanceReviewRepository reviewRepository;

    @Mock
    private PerformanceCriterionRepository criterionRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private PerformanceService performanceService;

    private Employee sampleEmployee;
    private Employee otherEmployee;
    private PerformanceCriterion activeCriterion;
    private Authentication hrAuth;
    private Authentication employeeAuth;

    @BeforeEach
    void setUp() {
        User employeeUser = new User(100L, "john", "pass", "john@kernova.com", "ACTIVE", null);
        sampleEmployee = new Employee();
        sampleEmployee.setId(10L);
        sampleEmployee.setUser(employeeUser);

        otherEmployee = new Employee();
        otherEmployee.setId(20L);

        activeCriterion = new PerformanceCriterion(1L, "Productivity", "Output volume", 2.0, true);

        hrAuth = new UsernamePasswordAuthenticationToken("hr@kernova.com", null,
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
        employeeAuth = new UsernamePasswordAuthenticationToken("john@kernova.com", null,
                List.of(new SimpleGrantedAuthority("ROLE_EMPLOYEE")));
    }

    private PerformanceEvaluation evaluation(Long criterionId, Integer score) {
        return new PerformanceEvaluation(null, criterionId, score, null);
    }

    private PerformanceReview draftReview(Long id) {
        PerformanceReview review = new PerformanceReview();
        review.setId(id);
        review.setEmployeeId(10L);
        review.setReviewerId(20L);
        review.setReviewPeriod("Q1-2026");
        review.setReviewDate(LocalDate.now());
        review.setStatus(PerformanceStatus.DRAFT);
        return review;
    }

    // ==================== Creating a review ====================

    @Test
    void testCreateReview_Success_ComputesWeightedOverallScore() {
        when(employeeRepository.findById(10L)).thenReturn(Optional.of(sampleEmployee));
        when(employeeRepository.findById(20L)).thenReturn(Optional.of(otherEmployee));
        when(criterionRepository.findById(1L)).thenReturn(Optional.of(activeCriterion));
        when(reviewRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        PerformanceReview result = performanceService.createReview(
                hrAuth, 10L, 20L, "Q1-2026", LocalDate.now(), null, null, null,
                List.of(evaluation(1L, 80)));

        assertNotNull(result);
        assertEquals(PerformanceStatus.DRAFT, result.getStatus());
        assertEquals(80.0, result.getOverallScore(), 0.001);
    }

    @Test
    void testCreateReview_EmployeeNotFound_ThrowsException() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                performanceService.createReview(hrAuth, 99L, 20L, "Q1-2026",
                        LocalDate.now(), null, null, null, List.of()));
    }

    @Test
    void testCreateReview_ReviewerNotFound_ThrowsException() {
        when(employeeRepository.findById(10L)).thenReturn(Optional.of(sampleEmployee));
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                performanceService.createReview(hrAuth, 10L, 99L, "Q1-2026",
                        LocalDate.now(), null, null, null, List.of()));
    }

    @Test
    void testCreateReview_ReviewerSameAsEmployee_ThrowsException() {
        when(employeeRepository.findById(10L)).thenReturn(Optional.of(sampleEmployee));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                performanceService.createReview(hrAuth, 10L, 10L, "Q1-2026",
                        LocalDate.now(), null, null, null, List.of()));
        assertTrue(ex.getMessage().contains("same as"));
    }

    @Test
    void testCreateReview_NonHrManager_Denied() {
        assertThrows(AccessDeniedException.class, () ->
                performanceService.createReview(employeeAuth, 10L, 20L, "Q1-2026",
                        LocalDate.now(), null, null, null, List.of()));
    }

    @Test
    void testCreateReview_InactiveCriterion_ThrowsException() {
        when(employeeRepository.findById(10L)).thenReturn(Optional.of(sampleEmployee));
        when(employeeRepository.findById(20L)).thenReturn(Optional.of(otherEmployee));
        when(criterionRepository.findById(2L))
                .thenReturn(Optional.of(new PerformanceCriterion(2L, "Old", null, 1.0, false)));

        assertThrows(IllegalArgumentException.class, () ->
                performanceService.createReview(hrAuth, 10L, 20L, "Q1-2026",
                        LocalDate.now(), null, null, null, List.of(evaluation(2L, 70))));
    }

    @Test
    void testCreateReview_DuplicateCriterion_ThrowsException() {
        when(employeeRepository.findById(10L)).thenReturn(Optional.of(sampleEmployee));
        when(employeeRepository.findById(20L)).thenReturn(Optional.of(otherEmployee));
        when(criterionRepository.findById(1L)).thenReturn(Optional.of(activeCriterion));

        assertThrows(IllegalArgumentException.class, () ->
                performanceService.createReview(hrAuth, 10L, 20L, "Q1-2026",
                        LocalDate.now(), null, null, null,
                        List.of(evaluation(1L, 70), evaluation(1L, 90))));
    }

    // ==================== Validation ====================

    @Test
    void testCreateReview_ScoreOutOfRange_ThrowsException() {
        when(employeeRepository.findById(10L)).thenReturn(Optional.of(sampleEmployee));
        when(employeeRepository.findById(20L)).thenReturn(Optional.of(otherEmployee));
        when(criterionRepository.findById(1L)).thenReturn(Optional.of(activeCriterion));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                performanceService.createReview(hrAuth, 10L, 20L, "Q1-2026",
                        LocalDate.now(), null, null, null, List.of(evaluation(1L, 150))));
        assertTrue(ex.getMessage().contains("between"));
    }

    @Test
    void testCreateReview_FutureDate_ThrowsException() {
        when(employeeRepository.findById(10L)).thenReturn(Optional.of(sampleEmployee));
        when(employeeRepository.findById(20L)).thenReturn(Optional.of(otherEmployee));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                performanceService.createReview(hrAuth, 10L, 20L, "Q1-2026",
                        LocalDate.now().plusDays(5), null, null, null, List.of()));
        assertTrue(ex.getMessage().contains("future"));
    }

    @Test
    void testCreateCriterion_NegativeWeight_ThrowsException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> performanceService.createCriterion("New", null, -1.0, true));
        assertTrue(ex.getMessage().contains("negative"));
    }

    @Test
    void testCreateCriterion_DuplicateName_ThrowsException() {
        when(criterionRepository.existsByName("Productivity")).thenReturn(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> performanceService.createCriterion("Productivity ", null, 1.0, true));
        assertTrue(ex.getMessage().contains("already in use"));
    }

    // ==================== Updating a review ====================

    @Test
    void testUpdateReview_Success_OnDraft() {
        PerformanceReview existing = draftReview(5L);
        when(reviewRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(employeeRepository.findById(20L)).thenReturn(Optional.of(otherEmployee));
        when(criterionRepository.findById(1L)).thenReturn(Optional.of(activeCriterion));
        when(reviewRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        PerformanceReview updated = performanceService.updateReview(
                hrAuth, 5L, 20L, "Q2-2026", LocalDate.now(), "Good progress", null, null,
                List.of(evaluation(1L, 65)));

        assertEquals("Q2-2026", updated.getReviewPeriod());
        assertEquals(65.0, updated.getOverallScore(), 0.001);
    }

    @Test
    void testUpdateReview_CompletedReview_Locked() {
        PerformanceReview completed = draftReview(5L);
        completed.setStatus(PerformanceStatus.COMPLETED);
        when(reviewRepository.findById(5L)).thenReturn(Optional.of(completed));

        AccessDeniedException ex = assertThrows(AccessDeniedException.class, () ->
                performanceService.updateReview(hrAuth, 5L, 20L, "Q2-2026",
                        LocalDate.now(), null, null, null, List.of()));
        assertTrue(ex.getMessage().contains("cannot be modified"));
    }

    // ==================== Status transitions ====================

    @Test
    void testSubmitReview_FromDraft_CompletesAndComputesScore() {
        PerformanceReview draft = draftReview(7L);
        PerformanceEvaluation weighted = evaluation(1L, 75);
        weighted.setCriterionWeight(2.0);
        draft.setEvaluations(List.of(weighted));
        when(reviewRepository.findById(7L)).thenReturn(Optional.of(draft));
        when(reviewRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        PerformanceReview submitted = performanceService.submitReview(hrAuth, 7L);

        assertEquals(PerformanceStatus.COMPLETED, submitted.getStatus());
        assertEquals(75.0, submitted.getOverallScore(), 0.001);
    }

    @Test
    void testSubmitReview_WithoutEvaluations_ThrowsException() {
        PerformanceReview draft = draftReview(7L);
        when(reviewRepository.findById(7L)).thenReturn(Optional.of(draft));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> performanceService.submitReview(hrAuth, 7L));
        assertTrue(ex.getMessage().contains("at least one evaluation"));
    }

    @Test
    void testApproveReview_FromCompleted_Approves() {
        PerformanceReview completed = draftReview(8L);
        completed.setStatus(PerformanceStatus.COMPLETED);
        when(reviewRepository.findById(8L)).thenReturn(Optional.of(completed));
        when(reviewRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        PerformanceReview approved = performanceService.approveReview(hrAuth, 8L);
        assertEquals(PerformanceStatus.APPROVED, approved.getStatus());
    }

    @Test
    void testApproveReview_FromDraft_ThrowsException() {
        PerformanceReview draft = draftReview(8L);
        when(reviewRepository.findById(8L)).thenReturn(Optional.of(draft));

        assertThrows(IllegalArgumentException.class, () -> performanceService.approveReview(hrAuth, 8L));
    }

    @Test
    void testDeleteReview_Approved_Denied() {
        PerformanceReview approved = draftReview(9L);
        approved.setStatus(PerformanceStatus.APPROVED);
        when(reviewRepository.findById(9L)).thenReturn(Optional.of(approved));

        assertThrows(AccessDeniedException.class, () -> performanceService.deleteReview(hrAuth, 9L));
    }

    // ==================== Authorization & visibility ====================

    @Test
    void testGetReviewById_EmployeeOwnsCompletedReview_Visible() {
        PerformanceReview completed = draftReview(11L);
        completed.setStatus(PerformanceStatus.COMPLETED);
        when(reviewRepository.findById(11L)).thenReturn(Optional.of(completed));
        mockCurrentEmployee(100L, 10L);

        PerformanceReview result = performanceService.getReviewById(employeeAuth, 11L);
        assertNotNull(result);
    }

    @Test
    void testGetReviewById_OtherEmployeesReview_Denied() {
        PerformanceReview completed = draftReview(11L);
        completed.setStatus(PerformanceStatus.COMPLETED);
        completed.setEmployeeId(99L);
        when(reviewRepository.findById(11L)).thenReturn(Optional.of(completed));
        mockCurrentEmployee(100L, 10L);

        assertThrows(AccessDeniedException.class, () -> performanceService.getReviewById(employeeAuth, 11L));
    }

    @Test
    void testSearchReviews_EmployeeScopedToOwnCompletedReviews() {
        mockCurrentEmployee(100L, 10L);
        when(reviewRepository.search(any(), anyInt(), anyInt()))
                .thenReturn(new PageResult<>(List.of(), 1, 10, 0, 0));

        ReviewFilter filter = new ReviewFilter(null, 3L, null, null, List.of(),
                null, null, null);
        performanceService.searchReviews(employeeAuth, filter, 1, 10);

        ArgumentCaptor<ReviewFilter> captor = ArgumentCaptor.forClass(ReviewFilter.class);
        verify(reviewRepository).search(captor.capture(), eq(1), eq(10));
        assertEquals(10L, captor.getValue().employeeId());
        assertEquals(List.of(PerformanceStatus.COMPLETED, PerformanceStatus.APPROVED),
                captor.getValue().statuses());
    }

    @Test
    void testSearchReviews_AdminKeepsOriginalFilter() {
        when(reviewRepository.search(any(), anyInt(), anyInt()))
                .thenReturn(new PageResult<>(List.of(), 1, 10, 0, 0));

        ReviewFilter filter = new ReviewFilter(10L, null, null, null,
                List.of(PerformanceStatus.DRAFT), null, null, null);
        performanceService.searchReviews(hrAuth, filter, 1, 10);

        verify(reviewRepository).search(eq(filter), eq(1), eq(10));
    }

    // ==================== Employee summary & stats ====================

    @Test
    void testGetEmployeePerformance_AggregatesScoresAndBreakdown() {
        when(employeeRepository.findById(10L)).thenReturn(Optional.of(sampleEmployee));

        PerformanceReview first = draftReview(1L);
        first.setStatus(PerformanceStatus.COMPLETED);
        first.setOverallScore(60.0);
        PerformanceEvaluation e1 = evaluation(1L, 50);
        e1.setCriterionName("Productivity");
        e1.setCriterionWeight(2.0);
        first.setEvaluations(List.of(e1));

        PerformanceReview second = draftReview(2L);
        second.setStatus(PerformanceStatus.APPROVED);
        second.setOverallScore(90.0);
        PerformanceEvaluation e2 = evaluation(1L, 85);
        e2.setCriterionName("Productivity");
        e2.setCriterionWeight(2.0);
        second.setEvaluations(List.of(e2));

        when(reviewRepository.findByEmployeeIdAndStatuses(eq(10L), any()))
                .thenReturn(List.of(first, second));

        PerformanceService.EmployeePerformanceData data =
                performanceService.getEmployeePerformance(hrAuth, 10L);

        assertEquals(75.0, data.averageScore(), 0.001);
        assertEquals(90.0, data.lastScore(), 0.001);
        assertEquals(2, data.reviewCount());
        assertEquals(1, data.criterionBreakdown().size());
        // (50*2 + 85*2) / (2+2) = 67.5
        assertEquals(67.5, data.criterionBreakdown().get(0).averageScore(), 0.001);
    }

    @Test
    void testGetStats_ComputesCompanyAverageTrendAndRankings() {
        PerformanceReview high = draftReview(1L);
        high.setStatus(PerformanceStatus.APPROVED);
        high.setOverallScore(95.0);
        high.setReviewDate(LocalDate.of(2026, 3, 1));
        PerformanceReview low = draftReview(2L);
        low.setEmployeeId(20L);
        low.setStatus(PerformanceStatus.COMPLETED);
        low.setOverallScore(55.0);
        low.setReviewDate(LocalDate.of(2026, 3, 15));

        Department engineering = new Department(1L, "Engineering");
        Employee topEmployee = new Employee();
        topEmployee.setId(10L);
        topEmployee.setUser(new User(100L, "top-performer", "x", "t@k.com", "ACTIVE", null));
        topEmployee.setDepartment(engineering);
        Employee weakEmployee = new Employee();
        weakEmployee.setId(20L);
        weakEmployee.setUser(new User(200L, "needs-work", "x", "w@k.com", "ACTIVE", null));
        weakEmployee.setDepartment(engineering);

        when(reviewRepository.findByStatuses(any())).thenReturn(List.of(high, low));
        when(reviewRepository.findByStatuses(List.of("DRAFT", "IN_PROGRESS"))).thenReturn(List.of(draftReview(3L)));
        when(employeeRepository.findAll()).thenReturn(List.of(topEmployee, weakEmployee));

        PerformanceService.PerformanceStatsData stats = performanceService.getStats(hrAuth);

        assertEquals(75.0, stats.companyAverageScore(), 0.001);
        assertEquals(2, stats.completedReviews());
        assertEquals(1, stats.pendingReviews());
        assertEquals(1, stats.departmentAverages().size());
        assertEquals("Engineering", stats.departmentAverages().get(0).departmentName());
        assertEquals(2, stats.topPerformers().size());
        assertEquals("top-performer", stats.topPerformers().get(0).employeeName());
        assertEquals("needs-work", stats.needsImprovement().get(0).employeeName());
        assertEquals(1, stats.trend().size());
        assertEquals("2026-03", stats.trend().get(0).periodLabel());
    }

    // ==================== Helpers ====================

    private void mockCurrentEmployee(Long userId, Long employeeId) {
        when(userRepository.findByEmail("john@kernova.com"))
                .thenReturn(Optional.of(new User(userId, "john", "x", "john@kernova.com", "ACTIVE", null)));
        Employee currentEmployee = new Employee();
        currentEmployee.setId(employeeId);
        when(employeeRepository.findByUserId(userId)).thenReturn(Optional.of(currentEmployee));
    }
}
