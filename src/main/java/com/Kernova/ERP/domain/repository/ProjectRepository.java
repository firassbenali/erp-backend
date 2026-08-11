package com.Kernova.ERP.domain.repository;

import com.Kernova.ERP.domain.model.Project;

import java.util.Optional;

public interface ProjectRepository {

    Optional<Project> findById(Long id);
}
