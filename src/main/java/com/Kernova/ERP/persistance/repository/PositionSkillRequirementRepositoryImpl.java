package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.domain.model.PositionSkillRequirement;
import com.Kernova.ERP.domain.repository.PositionSkillRequirementRepository;
import com.Kernova.ERP.persistance.entity.PositionEntity;
import com.Kernova.ERP.persistance.entity.PositionSkillRequirementEntity;
import com.Kernova.ERP.persistance.entity.SkillEntity;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class PositionSkillRequirementRepositoryImpl implements PositionSkillRequirementRepository {

    private final PositionSkillRequirementJpaRepository positionSkillRequirementJpaRepository;
    private final PositionJpaRepository positionJpaRepository;
    private final SkillJpaRepository skillJpaRepository;

    public PositionSkillRequirementRepositoryImpl(
            PositionSkillRequirementJpaRepository positionSkillRequirementJpaRepository,
            PositionJpaRepository positionJpaRepository,
            SkillJpaRepository skillJpaRepository) {
        this.positionSkillRequirementJpaRepository = positionSkillRequirementJpaRepository;
        this.positionJpaRepository = positionJpaRepository;
        this.skillJpaRepository = skillJpaRepository;
    }

    @Override
    public PositionSkillRequirement save(PositionSkillRequirement requirement) {
        PositionEntity positionEntity = positionJpaRepository.findById(requirement.getPositionId())
                .orElseThrow(() -> new IllegalArgumentException("Position not found with ID: " + requirement.getPositionId()));
        SkillEntity skillEntity = skillJpaRepository.findById(requirement.getSkillId())
                .orElseThrow(() -> new IllegalArgumentException("Skill not found with ID: " + requirement.getSkillId()));

        PositionSkillRequirementEntity entity = new PositionSkillRequirementEntity(positionEntity, skillEntity, requirement.getRequiredLevel(), requirement.isMandatory());
        entity.setId(requirement.getId());
        entity.setLastUpdated(requirement.getLastUpdated());

        PositionSkillRequirementEntity saved = positionSkillRequirementJpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public List<PositionSkillRequirement> findByPositionId(Long positionId) {
        return positionSkillRequirementJpaRepository.findByPositionId(positionId)
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public List<PositionSkillRequirement> findBySkillId(Long skillId) {
        return positionSkillRequirementJpaRepository.findBySkillId(skillId)
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public List<PositionSkillRequirement> findByMandatoryTrue() {
        return positionSkillRequirementJpaRepository.findByMandatoryTrue()
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public Optional<PositionSkillRequirement> findByPositionIdAndSkillId(Long positionId, Long skillId) {
        return positionSkillRequirementJpaRepository.findByPositionIdAndSkillId(positionId, skillId)
                .map(this::toDomain);
    }

    @Override
    public void deleteById(Long id) {
        positionSkillRequirementJpaRepository.deleteById(id);
    }

    @Override
    public void deleteByPositionId(Long positionId) {
        positionSkillRequirementJpaRepository.deleteByPositionId(positionId);
    }

    @Override
    public Long countByPositionId(Long positionId) {
        return positionSkillRequirementJpaRepository.countByPositionId(positionId);
    }

    @Override
    public Long countByMandatoryTrueAndPositionId(Long positionId) {
        return positionSkillRequirementJpaRepository.countByMandatoryTrueAndPositionId(positionId);
    }

    @Override
    public Optional<PositionSkillRequirement> findById(Long id) {
        return positionSkillRequirementJpaRepository.findById(id)
                .map(this::toDomain);
    }

    private PositionSkillRequirement toDomain(PositionSkillRequirementEntity entity) {
        PositionSkillRequirement requirement = new PositionSkillRequirement();
        requirement.setId(entity.getId());
        requirement.setPositionId(entity.getPosition().getId());
        requirement.setPositionTitle(entity.getPosition().getTitle());
        requirement.setSkillId(entity.getSkill().getId());
        requirement.setSkillName(entity.getSkill().getName());
        requirement.setCategory(entity.getSkill().getCategory());
        requirement.setRequiredLevel(entity.getRequiredLevel());
        requirement.setMandatory(entity.isMandatory());
        requirement.setLastUpdated(entity.getLastUpdated());
        return requirement;
    }
}