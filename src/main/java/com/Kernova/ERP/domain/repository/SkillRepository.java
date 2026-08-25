package com.Kernova.ERP.domain.repository;

import com.Kernova.ERP.domain.model.Skill;

import java.util.List;
import java.util.Optional;

public interface SkillRepository {

    Skill save(Skill skill);

    List<Skill> findAll();

    Optional<Skill> findById(Long id);

    void deleteById(Long id);

    boolean existsByName(String name);

    List<Skill> findByCategory(String category);

    List<Skill> findByCategoryAndActiveIsTrue(String category);

    List<Skill> findByActiveIsTrueOrderByNameAsc();

    Long countByActiveIsTrue();
}
