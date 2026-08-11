package com.Kernova.ERP.service.employeeskill;

import com.Kernova.ERP.domain.model.EmployeeSkill;
import com.Kernova.ERP.domain.repository.EmployeeRepository;
import com.Kernova.ERP.domain.repository.EmployeeSkillRepository;
import com.Kernova.ERP.domain.repository.SkillRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EmployeeSkillService {

    private final EmployeeSkillRepository employeeSkillRepository;
    private final EmployeeRepository employeeRepository;
    private final SkillRepository skillRepository;

    public EmployeeSkillService(
            EmployeeSkillRepository employeeSkillRepository,
            EmployeeRepository employeeRepository,
            SkillRepository skillRepository) {
        this.employeeSkillRepository = employeeSkillRepository;
        this.employeeRepository = employeeRepository;
        this.skillRepository = skillRepository;
    }

    public EmployeeSkill assignSkill(Long employeeId, Long skillId, String level) {
        if (employeeId == null) {
            throw new IllegalArgumentException("Employee ID cannot be null");
        }
        if (skillId == null) {
            throw new IllegalArgumentException("Skill ID cannot be null");
        }
        validateLevel(level);

        employeeRepository.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found with ID: " + employeeId));

        skillRepository.findById(skillId)
                .orElseThrow(() -> new IllegalArgumentException("Skill not found with ID: " + skillId));

        if (employeeSkillRepository.existsByEmployeeIdAndSkillId(employeeId, skillId)) {
            throw new IllegalArgumentException("Employee already has skill with ID: " + skillId);
        }

        EmployeeSkill employeeSkill = new EmployeeSkill(employeeId, skillId, null, level.trim());
        return employeeSkillRepository.save(employeeSkill);
    }

    public List<EmployeeSkill> getSkillsByEmployeeId(Long employeeId) {
        if (employeeId == null) {
            throw new IllegalArgumentException("Employee ID cannot be null");
        }
        employeeRepository.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found with ID: " + employeeId));

        return employeeSkillRepository.findByEmployeeId(employeeId);
    }

    public EmployeeSkill updateSkillLevel(Long employeeId, Long skillId, String level) {
        if (employeeId == null || skillId == null) {
            throw new IllegalArgumentException("Employee ID and Skill ID cannot be null");
        }
        validateLevel(level);

        EmployeeSkill existing = employeeSkillRepository.findByEmployeeIdAndSkillId(employeeId, skillId)
                .orElseThrow(() -> new IllegalArgumentException("Skill assignment not found for employee " + employeeId + " and skill " + skillId));

        existing.setLevel(level.trim());
        return employeeSkillRepository.save(existing);
    }

    @Transactional
    public void removeSkillFromEmployee(Long employeeId, Long skillId) {
        if (employeeId == null || skillId == null) {
            throw new IllegalArgumentException("Employee ID and Skill ID cannot be null");
        }

        employeeSkillRepository.findByEmployeeIdAndSkillId(employeeId, skillId)
                .orElseThrow(() -> new IllegalArgumentException("Skill assignment not found for employee " + employeeId + " and skill " + skillId));

        employeeSkillRepository.deleteByEmployeeIdAndSkillId(employeeId, skillId);
    }

    private void validateLevel(String level) {
        if (level == null || level.trim().isEmpty()) {
            throw new IllegalArgumentException("Skill level cannot be null or blank");
        }
        if (level.length() > 30) {
            throw new IllegalArgumentException("Skill level must not exceed 30 characters");
        }
    }
}
