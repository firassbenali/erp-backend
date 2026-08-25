package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.persistance.entity.EmployeeSkillEntity;
import com.Kernova.ERP.persistance.entity.EmployeeSkillId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EmployeeSkillJpaRepository extends JpaRepository<EmployeeSkillEntity, EmployeeSkillId> {

    List<EmployeeSkillEntity> findByIdEmployeeId(Long employeeId);

    boolean existsByIdEmployeeIdAndIdSkillId(Long employeeId, Long skillId);

    void deleteByIdEmployeeIdAndIdSkillId(Long employeeId, Long skillId);

    List<EmployeeSkillEntity> findByIdEmployeeIdAndLevel(Long employeeId, String level);

    List<EmployeeSkillEntity> findBySkillIdAndLevel(Long skillId, String level);

    @Query("SELECT COUNT(es) FROM EmployeeSkillEntity es WHERE es.id.employeeId = :employeeId AND es.level != es.targetLevel")
    Long countMissingSkillsByEmployeeId(@Param("employeeId") Long employeeId);
}