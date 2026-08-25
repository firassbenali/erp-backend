package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.persistance.entity.ProjectDocumentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JpaProjectDocumentRepository extends JpaRepository<ProjectDocumentEntity, Long> {

    List<ProjectDocumentEntity> findByProjectId(Long projectId);
}
