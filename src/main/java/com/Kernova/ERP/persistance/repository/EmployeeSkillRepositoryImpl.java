package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.domain.model.EmployeeSkill;
import com.Kernova.ERP.domain.repository.EmployeeSkillRepository;
import com.Kernova.ERP.persistance.entity.EmployeeEntity;
import com.Kernova.ERP.persistance.entity.EmployeeSkillEntity;
import com.Kernova.ERP.persistance.entity.SkillEntity;
import com.Kernova.ERP.web.mapper.EmployeeSkillMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class EmployeeSkillRepositoryImpl implements EmployeeSkillRepository {

    private final EmployeeSkillJpaRepository employeeSkillJpaRepository;
    private final EmployeeJpaRepository employeeJpaRepository;
    private final SkillJpaRepository skillJpaRepository;
    private final EmployeeSkillMapper employeeSkillMapper;

    public EmployeeSkillRepositoryImpl(
            EmployeeSkillJpaRepository employeeSkillJpaRepository,
            EmployeeJpaRepository employeeJpaRepository,
            SkillJpaRepository skillJpaRepository,
            EmployeeSkillMapper employeeSkillMapper) {
        this.employeeSkillJpaRepository = employeeSkillJpaRepository;
        this.employeeJpaRepository = employeeJpaRepository;
        this.skillJpaRepository = skillJpaRepository;
        this.employeeSkillMapper = employeeSkillMapper;
    }

    @Override
    public EmployeeSkill save(EmployeeSkill employeeSkill) {
        EmployeeEntity employeeEntity = employeeJpaRepository.findById(employeeSkill.getEmployeeId())
                .orElseThrow(() -> new IllegalArgumentException("Employee not found with ID: " + employeeSkill.getEmployeeId()));
        SkillEntity skillEntity = skillJpaRepository.findById(employeeSkill.getSkillId())
                .orElseThrow(() -> new IllegalArgumentException("Skill not found with ID: " + employeeSkill.getSkillId()));

        EmployeeSkillEntity entity = employeeSkillMapper.toEntity(employeeSkill, employeeEntity, skillEntity);
        EmployeeSkillEntity saved = employeeSkillJpaRepository.save(entity);
        return employeeSkillMapper.toDomain(saved);
    }

    @Override
    public List<EmployeeSkill> findByEmployeeId(Long employeeId) {
        return employeeSkillJpaRepository.findByIdEmployeeId(employeeId)
                .stream()
                .map(employeeSkillMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<EmployeeSkill> findByEmployeeIdAndSkillId(Long employeeId, Long skillId) {
        return employeeSkillJpaRepository.findAll()
                .stream()
                .filter(es -> es.getId() != null
                        && employeeId.equals(es.getId().getEmployeeId())
                        && skillId.equals(es.getId().getSkillId()))
                .findFirst()
                .map(employeeSkillMapper::toDomain);
    }

    @Override
    public void deleteByEmployeeIdAndSkillId(Long employeeId, Long skillId) {
        employeeSkillJpaRepository.deleteByIdEmployeeIdAndIdSkillId(employeeId, skillId);
    }

    @Override
    public boolean existsByEmployeeIdAndSkillId(Long employeeId, Long skillId) {
        return employeeSkillJpaRepository.existsByIdEmployeeIdAndIdSkillId(employeeId, skillId);
    }

    @Override
    public List<EmployeeSkill> findByEmployeeIdAndLevel(Long employeeId, String level) {
        return employeeSkillJpaRepository.findByIdEmployeeIdAndLevel(employeeId, level)
                .stream()
                .map(employeeSkillMapper::toDomain)
                .toList();
    }

    @Override
    public List<EmployeeSkill> findBySkillIdAndLevel(Long skillId, String level) {
        return employeeSkillJpaRepository.findBySkillIdAndLevel(skillId, level)
                .stream()
                .map(employeeSkillMapper::toDomain)
                .toList();
    }

    @Override
    public Long findMissingSkillCountByEmployeeId(Long employeeId) {
        return employeeSkillJpaRepository.countMissingSkillsByEmployeeId(employeeId);
    }
}