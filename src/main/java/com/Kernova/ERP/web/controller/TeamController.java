package com.Kernova.ERP.web.controller;

import com.Kernova.ERP.domain.model.Team;
import com.Kernova.ERP.service.team.TeamService;
import com.Kernova.ERP.web.dto.TeamDto;
import com.Kernova.ERP.web.dto.request.CreateTeamRequest;
import com.Kernova.ERP.web.dto.request.UpdateTeamRequest;
import com.Kernova.ERP.web.mapper.TeamMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teams")
public class TeamController {

    private final TeamService teamService;
    private final TeamMapper teamMapper;

    public TeamController(TeamService teamService, TeamMapper teamMapper) {
        this.teamService = teamService;
        this.teamMapper = teamMapper;
    }

    @PostMapping
    public ResponseEntity<TeamDto> createTeam(@Valid @RequestBody CreateTeamRequest request) {
        Team created = teamService.createTeam(request.getName(), request.getLeaderId());
        return ResponseEntity.status(HttpStatus.CREATED).body(teamMapper.toDto(created));
    }

    @GetMapping
    public ResponseEntity<List<TeamDto>> getAllTeams() {
        List<TeamDto> teams = teamService.getAllTeams()
                .stream()
                .map(teamMapper::toDto)
                .toList();
        return ResponseEntity.ok(teams);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TeamDto> getTeamById(@PathVariable Long id) {
        Team team = teamService.getTeamById(id);
        return ResponseEntity.ok(teamMapper.toDto(team));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TeamDto> updateTeam(@PathVariable Long id, @Valid @RequestBody UpdateTeamRequest request) {
        Team updated = teamService.updateTeam(id, request.getName(), request.getLeaderId());
        return ResponseEntity.ok(teamMapper.toDto(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTeam(@PathVariable Long id) {
        teamService.deleteTeam(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/members/{employeeId}")
    public ResponseEntity<TeamDto> addMember(@PathVariable Long id, @PathVariable Long employeeId) {
        Team updated = teamService.addMember(id, employeeId);
        return ResponseEntity.ok(teamMapper.toDto(updated));
    }

    @DeleteMapping("/{id}/members/{employeeId}")
    public ResponseEntity<TeamDto> removeMember(@PathVariable Long id, @PathVariable Long employeeId) {
        Team updated = teamService.removeMember(id, employeeId);
        return ResponseEntity.ok(teamMapper.toDto(updated));
    }
}
