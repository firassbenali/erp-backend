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
        Skill skill = new Skill(entity.getId(), entity.getName());
        skill.setCategory(entity.getCategory());
        skill.setDescription(entity.getDescription());
        skill.setActive(entity.isActive());
        return skill;
    }

    public SkillEntity toEntity(Skill domain) {
        if (domain == null) {
            return null;
        }
        SkillEntity entity = new SkillEntity(domain.getId(), domain.getName());
        entity.setCategory(domain.getCategory());
        entity.setDescription(domain.getDescription());
        entity.setActive(domain.isActive());
        return entity;
    }

    public SkillDto toDto(Skill domain) {
        if (domain == null) {
            return null;
        }
        SkillDto dto = new SkillDto(domain.getId(), domain.getName());
        dto.setCategory(domain.getCategory());
        dto.setDescription(domain.getDescription());
        dto.setActive(domain.isActive());
        return dto;
    }

    public Skill toDomain(CreateSkillRequest request) {
        if (request == null) {
            return null;
        }
        Skill skill = new Skill();
        skill.setName(request.getName());
        skill.setCategory(request.getCategory());
        skill.setDescription(request.getDescription());
        skill.setActive(request.getActive() != null ? request.getActive() : true);
        return skill;
    }

    public Skill toDomain(UpdateSkillRequest request) {
        if (request == null) {
            return null;
        }
        Skill skill = new Skill();
        skill.setName(request.getName());
        skill.setCategory(request.getCategory());
        skill.setDescription(request.getDescription());
        skill.setActive(request.getActive());
        return skill;
    }
}