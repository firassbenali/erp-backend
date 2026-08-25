package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.domain.model.PerformanceCriterion;
import com.Kernova.ERP.domain.repository.PerformanceCriterionRepository;
import com.Kernova.ERP.persistance.entity.PerformanceCriterionEntity;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class PerformanceCriterionRepositoryImpl implements PerformanceCriterionRepository {

    private final PerformanceCriterionJpaRepository jpaRepository;

    public PerformanceCriterionRepositoryImpl(PerformanceCriterionJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public PerformanceCriterion save(PerformanceCriterion criterion) {
        PerformanceCriterionEntity entity = new PerformanceCriterionEntity(
                criterion.getName(),
                criterion.getDescription(),
                criterion.getWeight(),
                criterion.isActive()
        );
        if (criterion.getId() != null) {
            PerformanceCriterionEntity existing = jpaRepository.findById(criterion.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Criterion not found with ID: " + criterion.getId()));
            existing.setName(criterion.getName());
            existing.setDescription(criterion.getDescription());
            existing.setWeight(criterion.getWeight());
            existing.setActive(criterion.isActive());
            entity = existing;
        }
        return toDomain(jpaRepository.save(entity));
    }

    @Override
    public List<PerformanceCriterion> findAll() {
        return jpaRepository.findAllByOrderByNameAsc()
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public List<PerformanceCriterion> findAllActive() {
        return jpaRepository.findByActiveTrueOrderByNameAsc()
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public Optional<PerformanceCriterion> findById(Long id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public boolean existsByName(String name) {
        return jpaRepository.existsByNameIgnoreCase(name);
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    private PerformanceCriterion toDomain(PerformanceCriterionEntity entity) {
        return new PerformanceCriterion(
                entity.getId(),
                entity.getName(),
                entity.getDescription(),
                entity.getWeight(),
                entity.isActive()
        );
    }
}
