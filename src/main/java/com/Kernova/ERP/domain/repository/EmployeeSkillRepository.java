package com.Kernova.ERP.domain.repository;

import com.Kernova.ERP.domain.model.EmployeeSkill;

import java.util.List;
import java.util.Optional;

public interface EmployeeSkillRepository {

    EmployeeSkill save(EmployeeSkill employeeSkill);

    List<EmployeeSkill> findByEmployeeId(Long employeeId);

    Optional<EmployeeSkill> findByEmployeeIdAndSkillId(Long employeeId, Long skillId);

    void deleteByEmployeeIdAndSkillId(Long employeeId, Long skillId);

    boolean existsByEmployeeIdAndSkillId(Long employeeId, Long skillId);

    List<EmployeeSkill> findByEmployeeIdAndLevel(Long employeeId, String level);

    List<EmployeeSkill> findBySkillIdAndLevel(Long skillId, String level);

    Long findMissingSkillCountByEmployeeId(Long employeeId);
}
