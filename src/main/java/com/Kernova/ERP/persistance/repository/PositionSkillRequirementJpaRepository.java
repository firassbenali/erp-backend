package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.persistance.entity.PositionSkillRequirementEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PositionSkillRequirementJpaRepository extends JpaRepository<PositionSkillRequirementEntity, Long> {

    List<PositionSkillRequirementEntity> findByPositionId(Long positionId);

    List<PositionSkillRequirementEntity> findBySkillId(Long skillId);

    List<PositionSkillRequirementEntity> findByMandatoryTrue();

    @Query("SELECT psr FROM PositionSkillRequirementEntity psr WHERE psr.position.id = :positionId AND psr.skill.id = :skillId")
    Optional<PositionSkillRequirementEntity> findByPositionIdAndSkillId(@Param("positionId") Long positionId, @Param("skillId") Long skillId);

    Long countByPositionId(Long positionId);

    Long countByMandatoryTrueAndPositionId(Long positionId);

    void deleteByPositionId(Long positionId);
}