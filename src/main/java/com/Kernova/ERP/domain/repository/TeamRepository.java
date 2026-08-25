package com.Kernova.ERP.domain.repository;

import com.Kernova.ERP.domain.model.Team;

import java.util.List;
import java.util.Optional;

public interface TeamRepository {

    Team save(Team team);

    List<Team> findAll();

    Optional<Team> findById(Long id);

    void deleteById(Long id);
}
