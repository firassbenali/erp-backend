package com.Kernova.ERP.web.controller;

import com.Kernova.ERP.domain.model.Skill;
import com.Kernova.ERP.service.skill.SkillService;
import com.Kernova.ERP.web.dto.SkillDto;
import com.Kernova.ERP.web.dto.request.CreateSkillRequest;
import com.Kernova.ERP.web.dto.request.UpdateSkillRequest;
import com.Kernova.ERP.web.mapper.SkillMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/skills")
public class SkillController {

    private final SkillService skillService;
    private final SkillMapper skillMapper;

    public SkillController(SkillService skillService, SkillMapper skillMapper) {
        this.skillService = skillService;
        this.skillMapper = skillMapper;
    }

    @PostMapping
    public ResponseEntity<SkillDto> createSkill(@Valid @RequestBody CreateSkillRequest request) {
        Skill skill = skillMapper.toDomain(request);
        Skill created = skillService.createSkill(skill);
        return ResponseEntity.status(HttpStatus.CREATED).body(skillMapper.toDto(created));
    }

    @GetMapping
    public ResponseEntity<List<SkillDto>> getAllSkills() {
        List<SkillDto> skills = skillService.getAllSkills()
                .stream()
                .map(skillMapper::toDto)
                .toList();
        return ResponseEntity.ok(skills);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SkillDto> getSkillById(@PathVariable Long id) {
        Skill skill = skillService.getSkillById(id);
        return ResponseEntity.ok(skillMapper.toDto(skill));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SkillDto> updateSkill(@PathVariable Long id, @Valid @RequestBody UpdateSkillRequest request) {
        Skill updated = skillService.updateSkill(id, skillMapper.toDomain(request));
        return ResponseEntity.ok(skillMapper.toDto(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSkill(@PathVariable Long id) {
        skillService.deleteSkill(id);
        return ResponseEntity.noContent().build();
    }
}
