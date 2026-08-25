package com.Kernova.ERP.web.mapper;

import com.Kernova.ERP.domain.model.Employee;
import com.Kernova.ERP.persistance.entity.EmployeeEntity;
import com.Kernova.ERP.web.dto.EmployeeDto;
import org.springframework.stereotype.Component;

@Component
public class EmployeeMapper {

    private final UserMapper userMapper;
    private final DepartmentMapper departmentMapper;
    private final PositionMapper positionMapper;

    public EmployeeMapper(UserMapper userMapper, DepartmentMapper departmentMapper, PositionMapper positionMapper) {
        this.userMapper = userMapper;
        this.departmentMapper = departmentMapper;
        this.positionMapper = positionMapper;
    }

    public Employee toDomain(EmployeeEntity entity) {
        if (entity == null) {
            return null;
        }
        Employee employee = new Employee();
        employee.setId(entity.getId());
        employee.setUser(userMapper.toDomain(entity.getUser()));
        employee.setDepartment(departmentMapper.toDomain(entity.getDepartment()));
        employee.setPosition(positionMapper.toDomain(entity.getPosition()));
        employee.setPhone(entity.getPhone());
        employee.setHireDate(entity.getHireDate());
        employee.setAvailability(entity.getAvailability());
        return employee;
    }

    public EmployeeEntity toEntity(Employee domain) {
        if (domain == null) {
            return null;
        }
        EmployeeEntity entity = new EmployeeEntity();
        entity.setId(domain.getId());
        entity.setUser(userMapper.toEntity(domain.getUser(), null));
        entity.setDepartment(departmentMapper.toEntity(domain.getDepartment()));
        entity.setPosition(positionMapper.toEntity(domain.getPosition()));
        entity.setPhone(domain.getPhone());
        entity.setHireDate(domain.getHireDate());
        entity.setAvailability(domain.getAvailability());
        return entity;
    }

    public EmployeeDto toDto(Employee employee) {
        if (employee == null) {
            return null;
        }
        EmployeeDto dto = new EmployeeDto();
        dto.setId(employee.getId());
        if (employee.getUser() != null) {
            dto.setUserId(employee.getUser().getId());
            dto.setUsername(employee.getUser().getUsername());
            dto.setUserEmail(employee.getUser().getEmail());
        }
        if (employee.getDepartment() != null) {
            dto.setDepartmentId(employee.getDepartment().getId());
            dto.setDepartmentName(employee.getDepartment().getName());
        }
        if (employee.getPosition() != null) {
            dto.setPositionId(employee.getPosition().getId());
            dto.setPositionTitle(employee.getPosition().getTitle());
        }
        dto.setPhone(employee.getPhone());
        dto.setHireDate(employee.getHireDate());
        dto.setAvailability(employee.getAvailability());
        return dto;
    }
}
