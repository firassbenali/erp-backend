package com.Kernova.ERP.service.skill;

import com.Kernova.ERP.domain.model.Skill;
import com.Kernova.ERP.domain.model.SkillCategory;
import com.Kernova.ERP.domain.repository.SkillRepository;
import com.Kernova.ERP.service.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SkillService {

    private final SkillRepository skillRepository;

    public SkillService(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    public Skill createSkill(Skill skill) {
        validateSkill(skill);
        if (skillRepository.existsByName(skill.getName().trim())) {
            throw new IllegalArgumentException("Skill with name '" + skill.getName() + "' already exists");
        }
        skill.setName(skill.getName().trim());
        skill.setActive(true);
        return skillRepository.save(skill);
    }

    public List<Skill> getAllSkills() {
        return skillRepository.findAll();
    }

    public List<Skill> getActiveSkills() {
        return skillRepository.findByActiveIsTrueOrderByNameAsc();
    }

    public List<Skill> getSkillsByCategory(SkillCategory category) {
        return skillRepository.findByCategoryAndActiveIsTrue(category.getValue());
    }

    public Skill getSkillById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Skill ID cannot be null");
        }
        return skillRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Skill not found with ID: " + id));
    }

    public Skill updateSkill(Long id, Skill updatedSkill) {
        validateSkill(updatedSkill);
        Skill existing = getSkillById(id);

        String trimmedName = updatedSkill.getName().trim();
        if (!existing.getName().equalsIgnoreCase(trimmedName) && skillRepository.existsByName(trimmedName)) {
            throw new IllegalArgumentException("Skill with name '" + trimmedName + "' already exists");
        }

        existing.setName(trimmedName);
        existing.setCategory(updatedSkill.getCategory());
        existing.setDescription(updatedSkill.getDescription());
        existing.setActive(updatedSkill.isActive());
        return skillRepository.save(existing);
    }

    public void deleteSkill(Long id) {
        Skill skill = getSkillById(id);
        if (!skill.isActive()) {
            throw new IllegalStateException("Cannot delete inactive skill");
        }
        skillRepository.deleteById(id);
    }

    public List<Skill> searchSkills(String keyword) {
        return skillRepository.findAll().stream()
                .filter(skill -> skill.getName().toLowerCase().contains(keyword.toLowerCase()))
                .collect(Collectors.toList());
    }

    public Long countByCategory(SkillCategory category) {
        return (long) skillRepository.findByCategoryAndActiveIsTrue(category.getValue()).size();
    }

    public Long countActiveSkills() {
        return skillRepository.countByActiveIsTrue();
    }

    private void validateSkill(Skill skill) {
        if (skill == null) {
            throw new IllegalArgumentException("Skill cannot be null");
        }
        if (skill.getName() == null || skill.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Skill name cannot be null or blank");
        }
        if (skill.getName().length() > 100) {
            throw new IllegalArgumentException("Skill name must not exceed 100 characters");
        }
        if (skill.getCategory() != null && !SkillCategory.isValid(skill.getCategory())) {
            throw new IllegalArgumentException("Invalid skill category. Valid categories: " + String.join(", ", SkillCategory.getAllValues()));
        }
    }
}
