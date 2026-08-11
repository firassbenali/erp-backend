package com.Kernova.ERP.web.mapper;

import com.Kernova.ERP.domain.model.Team;
import com.Kernova.ERP.persistance.entity.TeamEntity;
import com.Kernova.ERP.web.dto.TeamDto;
import org.springframework.stereotype.Component;

@Component
public class TeamMapper {

    private final EmployeeMapper employeeMapper;

    public TeamMapper(EmployeeMapper employeeMapper) {
        this.employeeMapper = employeeMapper;
    }

    public Team toDomain(TeamEntity entity) {
        if (entity == null) {
            return null;
        }
        Team team = new Team();
        team.setId(entity.getId());
        team.setName(entity.getName());
        team.setLeader(employeeMapper.toDomain(entity.getLeader()));
        return team;
    }

    public TeamEntity toEntity(Team domain) {
        if (domain == null) {
            return null;
        }
        TeamEntity entity = new TeamEntity();
        entity.setId(domain.getId());
        entity.setName(domain.getName());
        entity.setLeader(employeeMapper.toEntity(domain.getLeader()));
        return entity;
    }

    public TeamDto toDto(Team domain) {
        if (domain == null) {
            return null;
        }
        TeamDto dto = new TeamDto();
        dto.setId(domain.getId());
        dto.setName(domain.getName());
        if (domain.getLeader() != null) {
            dto.setLeaderId(domain.getLeader().getId());
            if (domain.getLeader().getUser() != null) {
                dto.setLeaderName(domain.getLeader().getUser().getUsername());
            }
        }
        return dto;
    }
}
