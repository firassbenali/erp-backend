package com.Kernova.ERP.domain.repository;

import com.Kernova.ERP.domain.model.PositionSkillRequirement;

import java.util.List;
import java.util.Optional;

public interface PositionSkillRequirementRepository {

    PositionSkillRequirement save(PositionSkillRequirement requirement);

    List<PositionSkillRequirement> findByPositionId(Long positionId);

    List<PositionSkillRequirement> findBySkillId(Long skillId);

    List<PositionSkillRequirement> findByMandatoryTrue();

    Optional<PositionSkillRequirement> findByPositionIdAndSkillId(Long positionId, Long skillId);

    void deleteById(Long id);

    void deleteByPositionId(Long positionId);

    Long countByPositionId(Long positionId);

    Long countByMandatoryTrueAndPositionId(Long positionId);

    Optional<PositionSkillRequirement> findById(Long id);
}