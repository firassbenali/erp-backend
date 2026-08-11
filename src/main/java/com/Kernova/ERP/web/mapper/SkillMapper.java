package com.Kernova.ERP.web.mapper;

import com.Kernova.ERP.domain.model.Skill;
import com.Kernova.ERP.persistance.entity.SkillEntity;
import com.Kernova.ERP.web.dto.SkillDto;
import com.Kernova.ERP.web.dto.request.CreateSkillRequest;
import com.Kernova.ERP.web.dto.request.UpdateSkillRequest;
import org.springframework.stereotype.Component;

@Component
public class SkillMapper {

    public Skill toDomain(SkillEntity entity) {
        if (entity == null) {
            return null;
        }
        return new Skill(entity.getId(), entity.getName());
    }

    public SkillEntity toEntity(Skill domain) {
        if (domain == null) {
            return null;
        }
        return new SkillEntity(domain.getId(), domain.getName());
    }

    public SkillDto toDto(Skill domain) {
        if (domain == null) {
            return null;
        }
        return new SkillDto(domain.getId(), domain.getName());
    }

    public Skill toDomain(CreateSkillRequest request) {
        if (request == null) {
            return null;
        }
        Skill skill = new Skill();
        skill.setName(request.getName());
        return skill;
    }

    public Skill toDomain(UpdateSkillRequest request) {
        if (request == null) {
            return null;
        }
        Skill skill = new Skill();
        skill.setName(request.getName());
        return skill;
    }
}
