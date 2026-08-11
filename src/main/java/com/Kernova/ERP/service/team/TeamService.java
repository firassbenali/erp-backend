package com.Kernova.ERP.service.team;

import com.Kernova.ERP.domain.model.Employee;
import com.Kernova.ERP.domain.model.Team;
import com.Kernova.ERP.domain.repository.EmployeeRepository;
import com.Kernova.ERP.domain.repository.TeamRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TeamService {

    private final TeamRepository teamRepository;
    private final EmployeeRepository employeeRepository;

    public TeamService(TeamRepository teamRepository, EmployeeRepository employeeRepository) {
        this.teamRepository = teamRepository;
        this.employeeRepository = employeeRepository;
    }

    public Team createTeam(String name, Long leaderId) {
        validateName(name);

        Employee leader = null;
        if (leaderId != null) {
            leader = employeeRepository.findById(leaderId)
                    .orElseThrow(() -> new IllegalArgumentException("Leader employee not found with ID: " + leaderId));
        }

        Team team = new Team();
        team.setName(name.trim());
        team.setLeader(leader);

        return teamRepository.save(team);
    }

    public List<Team> getAllTeams() {
        return teamRepository.findAll();
    }

    public Team getTeamById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Team ID cannot be null");
        }
        return teamRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Team not found with ID: " + id));
    }

    public Team updateTeam(Long id, String name, Long leaderId) {
        validateName(name);

        Team existing = getTeamById(id);

        Employee leader = null;
        if (leaderId != null) {
            leader = employeeRepository.findById(leaderId)
                    .orElseThrow(() -> new IllegalArgumentException("Leader employee not found with ID: " + leaderId));
        }

        existing.setName(name.trim());
        existing.setLeader(leader);

        return teamRepository.save(existing);
    }

    public void deleteTeam(Long id) {
        getTeamById(id);
        teamRepository.deleteById(id);
    }

    private void validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Team name cannot be null or blank");
        }
        if (name.length() > 100) {
            throw new IllegalArgumentException("Team name must not exceed 100 characters");
        }
    }
}
