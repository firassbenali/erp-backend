package com.Kernova.ERP.domain.repository;

import com.Kernova.ERP.domain.model.ProjectDocument;
import java.util.List;
import java.util.Optional;

public interface ProjectDocumentRepository {

    ProjectDocument save(ProjectDocument doc);

    Optional<ProjectDocument> findById(Long id);

    List<ProjectDocument> findByProjectId(Long projectId);

    void deleteById(Long id);
}
