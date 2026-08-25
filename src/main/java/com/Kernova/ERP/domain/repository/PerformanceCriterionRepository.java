package com.Kernova.ERP.domain.repository;

import com.Kernova.ERP.domain.model.PerformanceCriterion;

import java.util.List;
import java.util.Optional;

public interface PerformanceCriterionRepository {

    PerformanceCriterion save(PerformanceCriterion criterion);

    List<PerformanceCriterion> findAll();

    List<PerformanceCriterion> findAllActive();

    Optional<PerformanceCriterion> findById(Long id);

    boolean existsByName(String name);

    void deleteById(Long id);
}
