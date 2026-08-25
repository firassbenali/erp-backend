package com.Kernova.ERP.service.employeeskill;

import com.Kernova.ERP.domain.model.EmployeeSkill;
import com.Kernova.ERP.domain.model.SkillLevel;
import com.Kernova.ERP.domain.repository.EmployeeSkillRepository;
import com.Kernova.ERP.domain.repository.EmployeeRepository;
import com.Kernova.ERP.domain.repository.SkillRepository;
import com.Kernova.ERP.service.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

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
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with ID: " + employeeId));

        skillRepository.findById(skillId)
                .orElseThrow(() -> new ResourceNotFoundException("Skill not found with ID: " + skillId));

        if (employeeSkillRepository.existsByEmployeeIdAndSkillId(employeeId, skillId)) {
            throw new IllegalArgumentException("Employee already has skill with ID: " + skillId);
        }

        EmployeeSkill employeeSkill = new EmployeeSkill(employeeId, skillId, null, level.trim());
        return employeeSkillRepository.save(employeeSkill);
    }

    public EmployeeSkill assignSkillWithDetails(
            Long employeeId, Long skillId, String level, String targetLevel, Integer yearsOfExperience) {
        assignSkill(employeeId, skillId, level);

        EmployeeSkill employeeSkill = employeeSkillRepository.findByEmployeeIdAndSkillId(employeeId, skillId)
                .orElseThrow(() -> new ResourceNotFoundException("Skill assignment not created"));

        employeeSkill.setTargetLevel(targetLevel);
        employeeSkill.setYearsOfExperience(yearsOfExperience);
        employeeSkill.setLastAssessedDate(LocalDate.now().format(DateTimeFormatter.ISO_DATE));
        employeeSkill.setCertificationStatus("Pending");
        return employeeSkillRepository.save(employeeSkill);
    }

    public List<EmployeeSkill> getSkillsByEmployeeId(Long employeeId) {
        if (employeeId == null) {
            throw new IllegalArgumentException("Employee ID cannot be null");
        }
        employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with ID: " + employeeId));

        return employeeSkillRepository.findByEmployeeId(employeeId);
    }

    public EmployeeSkill updateSkillLevel(Long employeeId, Long skillId, String level) {
        if (employeeId == null || skillId == null) {
            throw new IllegalArgumentException("Employee ID and Skill ID cannot be null");
        }

        EmployeeSkill existing = employeeSkillRepository.findByEmployeeIdAndSkillId(employeeId, skillId)
                .orElseThrow(() -> new ResourceNotFoundException("Skill assignment not found for employee " + employeeId + " and skill " + skillId));

        existing.setLevel(level.trim());
        return employeeSkillRepository.save(existing);
    }

    public EmployeeSkill updateSkillLevelWithDetails(
            Long employeeId, Long skillId, String level, String targetLevel, Integer yearsOfExperience) {
        EmployeeSkill updated = updateSkillLevel(employeeId, skillId, level);

        updated.setTargetLevel(targetLevel);
        updated.setYearsOfExperience(yearsOfExperience);
        updated.setLastAssessedDate(LocalDate.now().format(DateTimeFormatter.ISO_DATE));
        updated.setCertificationStatus("Pending");
        return employeeSkillRepository.save(updated);
    }

    @Transactional
    public void removeSkillFromEmployee(Long employeeId, Long skillId) {
        if (employeeId == null || skillId == null) {
            throw new IllegalArgumentException("Employee ID and Skill ID cannot be null");
        }

        EmployeeSkill existing = employeeSkillRepository.findByEmployeeIdAndSkillId(employeeId, skillId)
                .orElseThrow(() -> new ResourceNotFoundException("Skill assignment not found for employee " + employeeId + " and skill " + skillId));

        employeeSkillRepository.deleteByEmployeeIdAndSkillId(employeeId, skillId);
    }

    public String calculateSkillGap(Long employeeId, Long skillId) {
        EmployeeSkill employeeSkill = employeeSkillRepository.findByEmployeeIdAndSkillId(employeeId, skillId)
                .orElseThrow(() -> new ResourceNotFoundException("Skill assignment not found for employee " + employeeId + " and skill " + skillId));

        String currentLevel = employeeSkill.getLevel();
        String targetLevel = employeeSkill.getTargetLevel();

        if (targetLevel == null || targetLevel.isEmpty()) {
            return "No target level set - current level is: " + currentLevel;
        }

        // Calculate gap based on level index
        int currentIndex = SkillLevel.getLevelIndex(currentLevel);
        int targetIndex = SkillLevel.getLevelIndex(targetLevel);

        if (currentIndex >= targetIndex) {
            return "At or above target level: " + currentLevel;
        }

        int gap = targetIndex - currentIndex;
        return "Gap: " + gap + " level" + (gap > 1 ? "s" : "") + " (" + currentLevel + " -> " + targetLevel + ")";
    }

    public String calculateSkillGapForProject(
            Long employeeId, Long skillId, String requiredLevel) {
        EmployeeSkill employeeSkill = employeeSkillRepository.findByEmployeeIdAndSkillId(employeeId, skillId)
                .orElse(null);

        String currentLevel = (employeeSkill != null) ? employeeSkill.getLevel() : null;
        String targetLevel = (employeeSkill != null) ? employeeSkill.getTargetLevel() : null;

        if (currentLevel == null) {
            return "Skill not assigned - current level: N/A, required: " + requiredLevel;
        }

        int currentIndex = SkillLevel.getLevelIndex(currentLevel);
        int requiredIndex = SkillLevel.getLevelIndex(requiredLevel);

        if (currentIndex >= requiredIndex) {
            return "Meet requirement: current " + currentLevel + " >= required " + requiredLevel;
        }

        int gap = requiredIndex - currentIndex;
        return "Gap: " + gap + " level" + (gap > 1 ? "s" : "") + " (current: " + currentLevel + ", required: " + requiredLevel + ")";
    }

    public List<EmployeeSkill> getEmployeesBySkillAndLevel(Long skillId, String level) {
        return employeeSkillRepository.findBySkillIdAndLevel(skillId, level);
    }

    public List<EmployeeSkill> getEmployeesWithGap(Long skillId, String requiredLevel) {
        return employeeSkillRepository.findBySkillIdAndLevel(skillId, requiredLevel);
    }

    public Long countMissingSkillsByEmployeeId(Long employeeId) {
        Long count = employeeSkillRepository.findMissingSkillCountByEmployeeId(employeeId);
        return count != null ? count : 0L;
    }

    private void validateLevel(String level) {
        if (level == null || level.trim().isEmpty()) {
            throw new IllegalArgumentException("Skill level cannot be null or blank");
        }
        if (level.length() > 30) {
            throw new IllegalArgumentException("Skill level must not exceed 30 characters");
        }
        if (!SkillLevel.isValid(level)) {
            throw new IllegalArgumentException("Invalid skill level. Valid levels: " + String.join(", ", SkillLevel.getAllValues()));
        }
    }
}