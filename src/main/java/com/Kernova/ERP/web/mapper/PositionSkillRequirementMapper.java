package com.Kernova.ERP.web.mapper;

import com.Kernova.ERP.domain.model.PositionSkillRequirement;
import com.Kernova.ERP.web.dto.PositionSkillRequirementDto;
import com.Kernova.ERP.web.dto.request.PositionSkillRequirementRequest;
import org.springframework.stereotype.Component;

@Component
public class PositionSkillRequirementMapper {

    public PositionSkillRequirement toDomain(PositionSkillRequirementRequest request) {
        if (request == null) {
            return null;
        }
        PositionSkillRequirement requirement = new PositionSkillRequirement();
        requirement.setPositionId(request.getPositionId());
        requirement.setSkillId(request.getSkillId());
        requirement.setRequiredLevel(request.getRequiredLevel());
        requirement.setMandatory(request.isMandatory());
        return requirement;
    }

    public PositionSkillRequirementDto toDto(PositionSkillRequirement requirement) {
        if (requirement == null) {
            return null;
        }
        PositionSkillRequirementDto dto = new PositionSkillRequirementDto();
        dto.setId(requirement.getId());
        dto.setPositionId(requirement.getPositionId());
        dto.setPositionTitle(requirement.getPositionTitle());
        dto.setSkillId(requirement.getSkillId());
        dto.setSkillName(requirement.getSkillName());
        dto.setCategory(requirement.getCategory());
        dto.setRequiredLevel(requirement.getRequiredLevel());
        dto.setMandatory(requirement.isMandatory());
        return dto;
    }
}