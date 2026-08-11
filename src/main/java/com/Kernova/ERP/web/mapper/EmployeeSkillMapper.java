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

        return new EmployeeSkill(employeeId, skillId, skillName, entity.getLevel());
    }

    public EmployeeSkillEntity toEntity(EmployeeSkill domain, EmployeeEntity employeeEntity, SkillEntity skillEntity) {
        if (domain == null) {
            return null;
        }
        return new EmployeeSkillEntity(employeeEntity, skillEntity, domain.getLevel());
    }

    public EmployeeSkillDto toDto(EmployeeSkill domain) {
        if (domain == null) {
            return null;
        }
        return new EmployeeSkillDto(domain.getEmployeeId(), domain.getSkillId(), domain.getSkillName(), domain.getLevel());
    }
}
