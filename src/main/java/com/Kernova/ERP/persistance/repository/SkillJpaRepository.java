package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.persistance.entity.SkillEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SkillJpaRepository extends JpaRepository<SkillEntity, Long> {

    boolean existsByName(String name);

    List<SkillEntity> findByCategory(String category);

    List<SkillEntity> findByCategoryAndActiveIsTrue(String category);

    List<SkillEntity> findByActiveIsTrueOrderByNameAsc();

    Long countByActiveIsTrue();
}