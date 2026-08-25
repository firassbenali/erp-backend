package com.Kernova.ERP.domain.repository;

import com.Kernova.ERP.domain.model.Employee;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository {

    Employee save(Employee employee);

    List<Employee> findAll();

    Optional<Employee> findById(Long id);

    List<Employee> findByDepartmentId(Long departmentId);

    List<Employee> findByPositionId(Long positionId);

    void deleteById(Long id);

    boolean existsByUserId(Long userId);

    Optional<Employee> findByUserId(Long userId);
}
