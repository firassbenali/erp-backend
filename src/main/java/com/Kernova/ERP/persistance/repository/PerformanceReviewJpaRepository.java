package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.persistance.entity.PerformanceReviewEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface PerformanceReviewJpaRepository
        extends JpaRepository<PerformanceReviewEntity, Long>, JpaSpecificationExecutor<PerformanceReviewEntity> {

    List<PerformanceReviewEntity> findByEmployeeIdAndStatusInOrderByReviewDateDesc(Long employeeId, List<String> statuses);

    List<PerformanceReviewEntity> findByStatusInOrderByReviewDateAsc(List<String> statuses);
}
