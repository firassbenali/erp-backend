package com.Kernova.ERP.web.mapper;

import com.Kernova.ERP.domain.model.EmployeeSkill;
import com.Kernova.ERP.persistance.entity.EmployeeEntity;
import com.Kernova.ERP.persistance.entity.EmployeeSkillEntity;
import com.Kernova.ERP.persistance.entity.SkillEntity;
import com.Kernova.ERP.web.dto.EmployeeSkillDto;
import org.springframework.stereotype.Component;

@Component
public class EmployeeSkillMapper {

    public EmployeeSkill toDomain(EmployeeSkillEntity entity) {
        if (entity == null) {
            return null;
        }
        Long employeeId = entity.getId() != null ? entity.getId().getEmployeeId() : null;
        Long skillId = entity.getId() != null ? entity.getId().getSkillId() : null;
        String skillName = entity.getSkill() != null ? entity.getSkill().getName() : null;

        EmployeeSkill skill = new EmployeeSkill(employeeId, skillId, skillName, entity.getLevel());
        skill.setTargetLevel(entity.getTargetLevel());
        skill.setYearsOfExperience(entity.getYearsOfExperience());
        skill.setLastAssessedDate(entity.getLastAssessedDate());
        skill.setCertificationStatus(entity.getCertificationStatus());
        return skill;
    }

    public EmployeeSkillEntity toEntity(EmployeeSkill domain, EmployeeEntity employeeEntity, SkillEntity skillEntity) {
        if (domain == null) {
            return null;
        }
        EmployeeSkillEntity entity = new EmployeeSkillEntity(employeeEntity, skillEntity, domain.getLevel());
        entity.setTargetLevel(domain.getTargetLevel());
        entity.setYearsOfExperience(domain.getYearsOfExperience());
        entity.setLastAssessedDate(domain.getLastAssessedDate());
        entity.setCertificationStatus(domain.getCertificationStatus());
        return entity;
    }

    public EmployeeSkillDto toDto(EmployeeSkill domain) {
        if (domain == null) {
            return null;
        }
        return new EmployeeSkillDto(
                domain.getEmployeeId(), 
                domain.getSkillId(), 
                domain.getSkillName(), 
                domain.getLevel(),
                domain.getTargetLevel(),
                domain.getYearsOfExperience(),
                domain.getLastAssessedDate(),
                domain.getCertificationStatus()
        );
    }
}