package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.domain.model.Project;
import com.Kernova.ERP.domain.repository.ProjectRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class ProjectRepositoryImpl implements ProjectRepository {

    private final ProjectJpaRepository projectJpaRepository;

    public ProjectRepositoryImpl(ProjectJpaRepository projectJpaRepository) {
        this.projectJpaRepository = projectJpaRepository;
    }

    @Override
    public Optional<Project> findById(Long id) {
        return projectJpaRepository.findById(id)
                .map(entity -> new Project(entity.getId(), entity.getName()));
    }
}
