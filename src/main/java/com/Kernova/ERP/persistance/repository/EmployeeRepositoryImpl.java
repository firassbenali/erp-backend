package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.domain.model.Employee;
import com.Kernova.ERP.domain.repository.EmployeeRepository;
import com.Kernova.ERP.web.mapper.EmployeeMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class EmployeeRepositoryImpl implements EmployeeRepository {

    private final EmployeeJpaRepository employeeJpaRepository;
    private final EmployeeMapper employeeMapper;

    public EmployeeRepositoryImpl(EmployeeJpaRepository employeeJpaRepository, EmployeeMapper employeeMapper) {
        this.employeeJpaRepository = employeeJpaRepository;
        this.employeeMapper = employeeMapper;
    }

    @Override
    public Employee save(Employee employee) {
        return employeeMapper.toDomain(
                employeeJpaRepository.save(
                        employeeMapper.toEntity(employee)
                )
        );
    }

    @Override
    public List<Employee> findAll() {
        return employeeJpaRepository.findAll()
                .stream()
                .map(employeeMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Employee> findById(Long id) {
        return employeeJpaRepository.findById(id)
                .map(employeeMapper::toDomain);
    }

    @Override
    public List<Employee> findByDepartmentId(Long departmentId) {
        return employeeJpaRepository.findByDepartmentId(departmentId)
                .stream()
                .map(employeeMapper::toDomain)
                .toList();
    }

    @Override
    public List<Employee> findByPositionId(Long positionId) {
        return employeeJpaRepository.findByPositionId(positionId)
                .stream()
                .map(employeeMapper::toDomain)
                .toList();
    }

    @Override
    public void deleteById(Long id) {
        employeeJpaRepository.deleteById(id);
    }

    @Override
    public boolean existsByUserId(Long userId) {
        return employeeJpaRepository.existsByUserId(userId);
    }

    @Override
    public Optional<Employee> findByUserId(Long userId) {
        return employeeJpaRepository.findByUserId(userId)
                .map(employeeMapper::toDomain);
    }
}
