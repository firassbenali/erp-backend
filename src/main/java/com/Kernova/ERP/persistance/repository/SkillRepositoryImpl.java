package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.domain.model.Skill;
import com.Kernova.ERP.domain.repository.SkillRepository;
import com.Kernova.ERP.web.mapper.SkillMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class SkillRepositoryImpl implements SkillRepository {

    private final SkillJpaRepository skillJpaRepository;
    private final SkillMapper skillMapper;

    public SkillRepositoryImpl(SkillJpaRepository skillJpaRepository, SkillMapper skillMapper) {
        this.skillJpaRepository = skillJpaRepository;
        this.skillMapper = skillMapper;
    }

    @Override
    public Skill save(Skill skill) {
        return skillMapper.toDomain(
                skillJpaRepository.save(
                        skillMapper.toEntity(skill)
                )
        );
    }

    @Override
    public List<Skill> findAll() {
        return skillJpaRepository.findAll()
                .stream()
                .map(skillMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Skill> findById(Long id) {
        return skillJpaRepository.findById(id)
                .map(skillMapper::toDomain);
    }

    @Override
    public void deleteById(Long id) {
        skillJpaRepository.deleteById(id);
    }

    @Override
    public boolean existsByName(String name) {
        return skillJpaRepository.existsByName(name);
    }

    @Override
    public List<Skill> findByCategory(String category) {
        return skillJpaRepository.findByCategory(category)
                .stream()
                .map(skillMapper::toDomain)
                .toList();
    }

    @Override
    public List<Skill> findByCategoryAndActiveIsTrue(String category) {
        return skillJpaRepository.findByCategoryAndActiveIsTrue(category)
                .stream()
                .map(skillMapper::toDomain)
                .toList();
    }

    @Override
    public List<Skill> findByActiveIsTrueOrderByNameAsc() {
        return skillJpaRepository.findByActiveIsTrueOrderByNameAsc()
                .stream()
                .map(skillMapper::toDomain)
                .toList();
    }

    @Override
    public Long countByActiveIsTrue() {
        return skillJpaRepository.countByActiveIsTrue();
    }
}