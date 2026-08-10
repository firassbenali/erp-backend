package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.domain.model.ProjectDocument;
import com.Kernova.ERP.domain.repository.ProjectDocumentRepository;
import com.Kernova.ERP.persistance.entity.ProjectDocumentEntity;
import com.Kernova.ERP.web.mapper.ProjectMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class ProjectDocumentRepositoryImpl implements ProjectDocumentRepository {

    private final JpaProjectDocumentRepository jpaProjectDocumentRepository;
    private final ProjectMapper projectMapper;

    public ProjectDocumentRepositoryImpl(JpaProjectDocumentRepository jpaProjectDocumentRepository, ProjectMapper projectMapper) {
        this.jpaProjectDocumentRepository = jpaProjectDocumentRepository;
        this.projectMapper = projectMapper;
    }

    @Override
    public ProjectDocument save(ProjectDocument doc) {
        ProjectDocumentEntity entity = projectMapper.toEntity(doc);
        ProjectDocumentEntity saved = jpaProjectDocumentRepository.save(entity);
        return projectMapper.toDomain(saved);
    }

    @Override
    public Optional<ProjectDocument> findById(Long id) {
        return jpaProjectDocumentRepository.findById(id).map(projectMapper::toDomain);
    }

    @Override
    public List<ProjectDocument> findByProjectId(Long projectId) {
        return jpaProjectDocumentRepository.findByProjectId(projectId)
                .stream()
                .map(projectMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(Long id) {
        jpaProjectDocumentRepository.deleteById(id);
    }
}
