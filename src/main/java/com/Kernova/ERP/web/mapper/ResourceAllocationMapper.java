package com.Kernova.ERP.web.mapper;

import com.Kernova.ERP.domain.model.Employee;
import com.Kernova.ERP.domain.model.Project;
import com.Kernova.ERP.domain.model.ResourceAllocation;
import com.Kernova.ERP.persistance.entity.EmployeeEntity;
import com.Kernova.ERP.persistance.entity.ProjectEntity;
import com.Kernova.ERP.persistance.entity.ResourceAllocationEntity;
import org.springframework.stereotype.Component;

@Component
public class ResourceAllocationMapper {

    private final EmployeeMapper employeeMapper;

    public ResourceAllocationMapper(EmployeeMapper employeeMapper) {
        this.employeeMapper = employeeMapper;
    }

    public ResourceAllocation toDomain(ResourceAllocationEntity entity) {
        if (entity == null) return null;

        ResourceAllocation domain = new ResourceAllocation();
        domain.setId(entity.getId());
        domain.setAllocationPercentage(entity.getAllocationPercentage());
        domain.setStartDate(entity.getStartDate());
        domain.setEndDate(entity.getEndDate());
        domain.setRole(entity.getRole());
        domain.setStatus(entity.getStatus());

        if (entity.getEmployee() != null) {
            domain.setEmployee(employeeMapper.toDomain(entity.getEmployee()));
        }
        if (entity.getProject() != null) {
            domain.setProject(toProjectDomain(entity.getProject()));
        }

        return domain;
    }

    public ResourceAllocationEntity toEntity(ResourceAllocation domain) {
        if (domain == null) return null;

        ResourceAllocationEntity entity = new ResourceAllocationEntity();
        entity.setId(domain.getId());
        entity.setAllocationPercentage(domain.getAllocationPercentage());
        entity.setStartDate(domain.getStartDate());
        entity.setEndDate(domain.getEndDate());
        entity.setRole(domain.getRole());
        entity.setStatus(domain.getStatus());

        if (domain.getEmployee() != null) {
            entity.setEmployee(toEmployeeEntity(domain.getEmployee()));
        }
        if (domain.getProject() != null) {
            entity.setProject(toProjectEntity(domain.getProject()));
        }

        return entity;
    }

    private Employee toEmployeeDomain(EmployeeEntity entity) {
        Employee domain = new Employee();
        domain.setId(entity.getId());
        // Note: user, department, position are not loaded here by default
        // They would need to be loaded separately if needed
        return domain;
    }

    private EmployeeEntity toEmployeeEntity(Employee domain) {
        EmployeeEntity entity = new EmployeeEntity();
        entity.setId(domain.getId());
        return entity;
    }

    private Project toProjectDomain(ProjectEntity entity) {
        Project domain = new Project();
        domain.setId(entity.getId());
        domain.setName(entity.getName());
        domain.setStatus(entity.getStatus());
        domain.setStartDate(entity.getStartDate());
        domain.setEndDate(entity.getEndDate());
        return domain;
    }

    private ProjectEntity toProjectEntity(Project domain) {
        ProjectEntity entity = new ProjectEntity();
        entity.setId(domain.getId());
        return entity;
    }
}