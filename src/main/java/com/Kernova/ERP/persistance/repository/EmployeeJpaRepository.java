package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.persistance.entity.EmployeeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EmployeeJpaRepository extends JpaRepository<EmployeeEntity, Long> {

    List<EmployeeEntity> findByDepartmentId(Long departmentId);

    List<EmployeeEntity> findByPositionId(Long positionId);

    boolean existsByUserId(Long userId);

    Optional<EmployeeEntity> findByUserId(Long userId);
}
