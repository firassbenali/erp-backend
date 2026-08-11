package com.Kernova.ERP.web.mapper;

import com.Kernova.ERP.domain.model.Task;
import com.Kernova.ERP.persistance.entity.EmployeeEntity;
import com.Kernova.ERP.persistance.entity.ProjectEntity;
import com.Kernova.ERP.persistance.entity.TaskEntity;
import com.Kernova.ERP.web.dto.TaskDto;
import org.springframework.stereotype.Component;

@Component
public class TaskMapper {

    private final EmployeeMapper employeeMapper;

    public TaskMapper(EmployeeMapper employeeMapper) {
        this.employeeMapper = employeeMapper;
    }

    public Task toDomain(TaskEntity entity) {
        if (entity == null) return null;

        Task task = new Task();
        task.setId(entity.getId());
        task.setTitle(entity.getTitle());
        task.setDescription(entity.getDescription());
        task.setPriority(entity.getPriority());
        task.setStatus(entity.getStatus());
        task.setDeadline(entity.getDeadline());

        if (entity.getProject() != null) {
            com.Kernova.ERP.domain.model.Project project = new com.Kernova.ERP.domain.model.Project();
            project.setId(entity.getProject().getId());
            project.setName(entity.getProject().getName());
            task.setProject(project);
        }

        task.setEmployee(employeeMapper.toDomain(entity.getEmployee()));
        return task;
    }

    public TaskEntity toEntity(Task domain, ProjectEntity projectEntity, EmployeeEntity employeeEntity) {
        if (domain == null) return null;

        TaskEntity entity = new TaskEntity();
        entity.setId(domain.getId());
        entity.setTitle(domain.getTitle());
        entity.setDescription(domain.getDescription());
        entity.setPriority(domain.getPriority());
        entity.setStatus(domain.getStatus());
        entity.setDeadline(domain.getDeadline());
        entity.setProject(projectEntity);
        entity.setEmployee(employeeEntity);
        return entity;
    }

    public TaskDto toDto(Task domain) {
        if (domain == null) return null;

        TaskDto dto = new TaskDto();
        dto.setId(domain.getId());
        dto.setTitle(domain.getTitle());
        dto.setDescription(domain.getDescription());
        dto.setPriority(domain.getPriority());
        dto.setStatus(domain.getStatus());
        dto.setDeadline(domain.getDeadline());

        if (domain.getProject() != null) {
            dto.setProjectId(domain.getProject().getId());
            dto.setProjectName(domain.getProject().getName());
        }
        if (domain.getEmployee() != null) {
            dto.setEmployeeId(domain.getEmployee().getId());
            if (domain.getEmployee().getUser() != null) {
                dto.setEmployeeName(domain.getEmployee().getUser().getUsername());
            }
        }
        return dto;
    }
}
