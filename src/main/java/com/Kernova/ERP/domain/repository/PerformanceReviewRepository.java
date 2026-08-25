package com.Kernova.ERP.domain.repository;

import com.Kernova.ERP.domain.model.PageResult;
import com.Kernova.ERP.domain.model.PerformanceReview;
import com.Kernova.ERP.domain.model.ReviewFilter;

import java.util.List;
import java.util.Optional;

public interface PerformanceReviewRepository {

    PerformanceReview save(PerformanceReview review);

    Optional<PerformanceReview> findById(Long id);

    PageResult<PerformanceReview> search(ReviewFilter filter, int page, int size);

    List<PerformanceReview> findByEmployeeIdAndStatuses(Long employeeId, List<String> statuses);

    List<PerformanceReview> findByStatuses(List<String> statuses);

    void deleteById(Long id);
}
