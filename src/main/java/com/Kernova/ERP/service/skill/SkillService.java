package com.Kernova.ERP.service.skill;

import com.Kernova.ERP.domain.model.Skill;
import com.Kernova.ERP.domain.repository.SkillRepository;
import org.springframework.stereotype.Service;

import java.util.List;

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
        return skillRepository.save(skill);
    }

    public List<Skill> getAllSkills() {
        return skillRepository.findAll();
    }

    public Skill getSkillById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Skill ID cannot be null");
        }
        return skillRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Skill not found with ID: " + id));
    }

    public Skill updateSkill(Long id, Skill updatedSkill) {
        validateSkill(updatedSkill);
        Skill existing = getSkillById(id);

        String trimmedName = updatedSkill.getName().trim();
        if (!existing.getName().equalsIgnoreCase(trimmedName) && skillRepository.existsByName(trimmedName)) {
            throw new IllegalArgumentException("Skill with name '" + trimmedName + "' already exists");
        }

        existing.setName(trimmedName);
        return skillRepository.save(existing);
    }

    public void deleteSkill(Long id) {
        getSkillById(id);
        skillRepository.deleteById(id);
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
    }
}
