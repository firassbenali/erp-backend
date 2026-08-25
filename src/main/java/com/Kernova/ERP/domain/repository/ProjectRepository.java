package com.Kernova.ERP.domain.repository;

import com.Kernova.ERP.domain.model.Project;
import java.util.List;
import java.util.Optional;

public interface ProjectRepository {

    Project save(Project project);

    Optional<Project> findById(Long id);

    List<Project> findAll();

    void deleteById(Long id);

    List<Project> searchAndFilter(String name, String status, String currentPhase, String priority);
}
