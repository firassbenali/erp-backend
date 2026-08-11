package com.Kernova.ERP.service.department;

import com.Kernova.ERP.domain.model.Department;
import com.Kernova.ERP.domain.repository.DepartementRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DepartmentService {

    private final DepartementRepository departmentRepository;

    public DepartmentService(
            DepartementRepository departmentRepository) {

        this.departmentRepository = departmentRepository;
    }

    public Department createDepartment(Department department) {

        return departmentRepository.save(department);
    }

    public List<Department> getAllDepartments() {

        return departmentRepository.findAll();
    }

    public Department getDepartmentById(Long id) {

        return departmentRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Department not found with ID: " + id
                        )
                );
    }

    public Department updateDepartment(
            Long id,
            Department updatedDepartment) {

        Department existing = getDepartmentById(id);

        existing.setName(updatedDepartment.getName());

        return departmentRepository.save(existing);
    }

    public void deleteDepartment(Long id) {

        getDepartmentById(id);

        departmentRepository.deleteById(id);
    }
}