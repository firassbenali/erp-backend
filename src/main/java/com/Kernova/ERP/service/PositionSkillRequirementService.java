package com.Kernova.ERP.service;

import com.Kernova.ERP.domain.model.PositionSkillRequirement;
import com.Kernova.ERP.domain.repository.PositionSkillRequirementRepository;
import com.Kernova.ERP.service.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class PositionSkillRequirementService {

    private final PositionSkillRequirementRepository positionSkillRequirementRepository;

    public PositionSkillRequirementService(PositionSkillRequirementRepository positionSkillRequirementRepository) {
        this.positionSkillRequirementRepository = positionSkillRequirementRepository;
    }

    public PositionSkillRequirement createRequirement(PositionSkillRequirement requirement) {
        requirement.setLastUpdated(java.time.LocalDateTime.now());
        return positionSkillRequirementRepository.save(requirement);
    }

    public List<PositionSkillRequirement> getRequirementsByPosition(Long positionId) {
        return positionSkillRequirementRepository.findByPositionId(positionId);
    }

    public List<PositionSkillRequirement> getRequirementsBySkill(Long skillId) {
        return positionSkillRequirementRepository.findBySkillId(skillId);
    }

    public List<PositionSkillRequirement> getMandatoryRequirements() {
        return positionSkillRequirementRepository.findByMandatoryTrue();
    }

    public Optional<PositionSkillRequirement> getRequirementByPositionAndSkill(Long positionId, Long skillId) {
        return positionSkillRequirementRepository.findByPositionIdAndSkillId(positionId, skillId);
    }

    public Long countRequirementsByPosition(Long positionId) {
        return positionSkillRequirementRepository.countByPositionId(positionId);
    }

    public Long countMandatoryByPosition(Long positionId) {
        return positionSkillRequirementRepository.countByMandatoryTrueAndPositionId(positionId);
    }

    @Transactional
    public void deleteByPositionId(Long positionId) {
        positionSkillRequirementRepository.deleteByPositionId(positionId);
    }

    @Transactional
    public void deleteById(Long id) {
        positionSkillRequirementRepository.deleteById(id);
    }

    public PositionSkillRequirement getById(Long id) {
        return positionSkillRequirementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Position skill requirement not found with ID: " + id));
    }
}