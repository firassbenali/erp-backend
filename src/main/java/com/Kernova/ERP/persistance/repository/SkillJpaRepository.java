package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.persistance.entity.SkillEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SkillJpaRepository extends JpaRepository<SkillEntity, Long> {
    boolean existsByName(String name);
}
