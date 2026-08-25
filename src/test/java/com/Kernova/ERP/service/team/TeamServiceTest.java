package com.Kernova.ERP.service.team;

import com.Kernova.ERP.domain.model.Employee;
import com.Kernova.ERP.domain.model.Team;
import com.Kernova.ERP.domain.repository.EmployeeRepository;
import com.Kernova.ERP.domain.repository.TeamRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TeamServiceTest {

    @Mock
    private TeamRepository teamRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private TeamService teamService;

    private Employee sampleEmployee;
    private Team sampleTeam;

    @BeforeEach
    void setUp() {
        sampleEmployee = new Employee();
        sampleEmployee.setId(1L);

        sampleTeam = new Team(10L, "Engineering Team", sampleEmployee);
    }

    @Test
    void testCreateTeam_WithLeader_Success() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(sampleEmployee));
        when(teamRepository.save(any(Team.class))).thenReturn(sampleTeam);

        Team created = teamService.createTeam("Engineering Team", 1L);

        assertNotNull(created);
        assertEquals(10L, created.getId());
        assertEquals("Engineering Team", created.getName());
        assertEquals(sampleEmployee, created.getLeader());
    }

    @Test
    void testCreateTeam_WithoutLeader_Success() {
        Team teamNoLeader = new Team(11L, "QA Team", null);
        when(teamRepository.save(any(Team.class))).thenReturn(teamNoLeader);

        Team created = teamService.createTeam("QA Team", null);

        assertNotNull(created);
        assertNull(created.getLeader());
    }

    @Test
    void testCreateTeam_LeaderNotFound_ThrowsException() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                teamService.createTeam("Dev Team", 99L)
        );
    }

    @Test
    void testCreateTeam_BlankName_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () ->
                teamService.createTeam("  ", null)
        );
    }

    @Test
    void testGetTeamById_Success() {
        when(teamRepository.findById(10L)).thenReturn(Optional.of(sampleTeam));

        Team found = teamService.getTeamById(10L);

        assertNotNull(found);
        assertEquals(10L, found.getId());
    }

    @Test
    void testGetTeamById_NotFound_ThrowsException() {
        when(teamRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> teamService.getTeamById(99L));
    }

    @Test
    void testGetAllTeams() {
        when(teamRepository.findAll()).thenReturn(List.of(sampleTeam));

        List<Team> list = teamService.getAllTeams();

        assertEquals(1, list.size());
    }

    @Test
    void testUpdateTeam_Success() {
        when(teamRepository.findById(10L)).thenReturn(Optional.of(sampleTeam));
        when(teamRepository.save(any(Team.class))).thenReturn(new Team(10L, "Updated Team", null));

        Team updated = teamService.updateTeam(10L, "Updated Team", null);

        assertNotNull(updated);
        assertEquals("Updated Team", updated.getName());
    }

    @Test
    void testDeleteTeam_Success() {
        when(teamRepository.findById(10L)).thenReturn(Optional.of(sampleTeam));
        doNothing().when(teamRepository).deleteById(10L);

        teamService.deleteTeam(10L);

        verify(teamRepository).deleteById(10L);
    }
}
