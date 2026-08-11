package com.Kernova.ERP.web.mapper;

import com.Kernova.ERP.domain.model.Department;
import com.Kernova.ERP.persistance.entity.DepartementEntity;
import org.springframework.stereotype.Component;

@Component
public class DepartmentMapper {

    public Department toDomain(DepartementEntity entity) {

        if (entity == null) {
            return null;
        }

        Department department = new Department();

        department.setId(entity.getId());
        department.setName(entity.getName());

        return department;
    }

    public DepartementEntity toEntity(Department department) {

        if (department == null) {
            return null;
        }

        DepartementEntity entity = new DepartementEntity();

        entity.setId(department.getId());
        entity.setName(department.getName());

        return entity;
    }
}