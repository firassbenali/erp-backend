package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.domain.model.Task;
import com.Kernova.ERP.domain.repository.TaskRepository;
import com.Kernova.ERP.persistance.entity.EmployeeEntity;
import com.Kernova.ERP.persistance.entity.ProjectEntity;
import com.Kernova.ERP.persistance.entity.TaskEntity;
import com.Kernova.ERP.web.mapper.TaskMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class TaskRepositoryImpl implements TaskRepository {

    private final TaskJpaRepository taskJpaRepository;
    private final ProjectJpaRepository projectJpaRepository;
    private final EmployeeJpaRepository employeeJpaRepository;
    private final TaskMapper taskMapper;

    public TaskRepositoryImpl(
            TaskJpaRepository taskJpaRepository,
            ProjectJpaRepository projectJpaRepository,
            EmployeeJpaRepository employeeJpaRepository,
            TaskMapper taskMapper) {
        this.taskJpaRepository = taskJpaRepository;
        this.projectJpaRepository = projectJpaRepository;
        this.employeeJpaRepository = employeeJpaRepository;
        this.taskMapper = taskMapper;
    }

    @Override
    public Task save(Task task) {
        ProjectEntity projectEntity = null;
        if (task.getProject() != null && task.getProject().getId() != null) {
            projectEntity = projectJpaRepository.findById(task.getProject().getId()).orElse(null);
        }

        EmployeeEntity employeeEntity = null;
        if (task.getEmployee() != null && task.getEmployee().getId() != null) {
            employeeEntity = employeeJpaRepository.findById(task.getEmployee().getId()).orElse(null);
        }

        TaskEntity entity = taskMapper.toEntity(task, projectEntity, employeeEntity);
        TaskEntity saved = taskJpaRepository.save(entity);
        return taskMapper.toDomain(saved);
    }

    @Override
    public List<Task> findAll() {
        return taskJpaRepository.findAll().stream().map(taskMapper::toDomain).toList();
    }

    @Override
    public Optional<Task> findById(Long id) {
        return taskJpaRepository.findById(id).map(taskMapper::toDomain);
    }

    @Override
    public List<Task> findByProjectId(Long projectId) {
        return taskJpaRepository.findByProjectId(projectId).stream().map(taskMapper::toDomain).toList();
    }

    @Override
    public List<Task> findByEmployeeId(Long employeeId) {
        return taskJpaRepository.findByEmployeeId(employeeId).stream().map(taskMapper::toDomain).toList();
    }

    @Override
    public List<Task> findByStatus(String status) {
        return taskJpaRepository.findByStatus(status).stream().map(taskMapper::toDomain).toList();
    }

    @Override
    public void deleteById(Long id) {
        taskJpaRepository.deleteById(id);
    }
}
