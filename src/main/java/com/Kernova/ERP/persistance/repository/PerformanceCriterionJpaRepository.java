package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.persistance.entity.PerformanceCriterionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PerformanceCriterionJpaRepository extends JpaRepository<PerformanceCriterionEntity, Long> {

    List<PerformanceCriterionEntity> findAllByOrderByNameAsc();

    List<PerformanceCriterionEntity> findByActiveTrueOrderByNameAsc();

    boolean existsByNameIgnoreCase(String name);
}
