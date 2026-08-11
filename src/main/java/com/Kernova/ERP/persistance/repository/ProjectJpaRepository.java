package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.persistance.entity.ProjectEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectJpaRepository extends JpaRepository<ProjectEntity, Long> {
}
