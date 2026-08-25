package com.Kernova.ERP.domain.repository;

import com.Kernova.ERP.domain.model.Department;

import  java.util.List;
import  java.util.Optional;

public interface DepartementRepository {

    Department save(Department department);

    List<Department> findAll();

    Optional<Department> findById(Long id);

    void deleteById(Long id);


}
