package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.domain.model.Project;
import com.Kernova.ERP.domain.repository.ProjectRepository;
import com.Kernova.ERP.persistance.entity.ProjectEntity;
import com.Kernova.ERP.web.mapper.ProjectMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class ProjectRepositoryImpl implements ProjectRepository {

    private final JpaProjectRepository jpaProjectRepository;
    private final ProjectMapper projectMapper;

    public ProjectRepositoryImpl(JpaProjectRepository jpaProjectRepository, ProjectMapper projectMapper) {
        this.jpaProjectRepository = jpaProjectRepository;
        this.projectMapper = projectMapper;
    }

    @Override
    public Project save(Project project) {
        ProjectEntity entity = projectMapper.toEntity(project);
        ProjectEntity saved = jpaProjectRepository.save(entity);
        return projectMapper.toDomain(saved);
    }

    @Override
    public Optional<Project> findById(Long id) {
        return jpaProjectRepository.findById(id).map(projectMapper::toDomain);
    }

    @Override
    public List<Project> findAll() {
        return jpaProjectRepository.findAll()
                .stream()
                .map(projectMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(Long id) {
        jpaProjectRepository.deleteById(id);
    }

    @Override
    public List<Project> searchAndFilter(String name, String status, String currentPhase, String priority) {
        return jpaProjectRepository.searchAndFilter(name, status, currentPhase, priority)
                .stream()
                .map(projectMapper::toDomain)
                .collect(Collectors.toList());
    }
}
