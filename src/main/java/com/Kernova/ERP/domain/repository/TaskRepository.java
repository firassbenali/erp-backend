package com.Kernova.ERP.domain.repository;

import com.Kernova.ERP.domain.model.Task;

import java.util.List;
import java.util.Optional;

public interface TaskRepository {

    Task save(Task task);

    List<Task> findAll();

    Optional<Task> findById(Long id);

    List<Task> findByProjectId(Long projectId);

    List<Task> findByEmployeeId(Long employeeId);

    List<Task> findByStatus(String status);

    void deleteById(Long id);
}
