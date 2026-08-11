package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.persistance.entity.EmployeeSkillEntity;
import com.Kernova.ERP.persistance.entity.EmployeeSkillId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmployeeSkillJpaRepository extends JpaRepository<EmployeeSkillEntity, EmployeeSkillId> {

    List<EmployeeSkillEntity> findByIdEmployeeId(Long employeeId);

    boolean existsByIdEmployeeIdAndIdSkillId(Long employeeId, Long skillId);

    void deleteByIdEmployeeIdAndIdSkillId(Long employeeId, Long skillId);
}
