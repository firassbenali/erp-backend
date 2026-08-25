package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.domain.model.Team;
import com.Kernova.ERP.domain.repository.TeamRepository;
import com.Kernova.ERP.web.mapper.TeamMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class TeamRepositoryImpl implements TeamRepository {

    private final TeamJpaRepository teamJpaRepository;
    private final TeamMapper teamMapper;

    public TeamRepositoryImpl(TeamJpaRepository teamJpaRepository, TeamMapper teamMapper) {
        this.teamJpaRepository = teamJpaRepository;
        this.teamMapper = teamMapper;
    }

    @Override
    public Team save(Team team) {
        return teamMapper.toDomain(
                teamJpaRepository.save(
                        teamMapper.toEntity(team)
                )
        );
    }

    @Override
    public List<Team> findAll() {
        return teamJpaRepository.findAll()
                .stream()
                .map(teamMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Team> findById(Long id) {
        return teamJpaRepository.findById(id)
                .map(teamMapper::toDomain);
    }

    @Override
    public void deleteById(Long id) {
        teamJpaRepository.deleteById(id);
    }
}
