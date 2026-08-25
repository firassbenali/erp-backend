package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.persistance.entity.TaskEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskJpaRepository extends JpaRepository<TaskEntity, Long> {

    List<TaskEntity> findByProjectId(Long projectId);

    List<TaskEntity> findByEmployeeId(Long employeeId);

    List<TaskEntity> findByStatus(String status);
}
