package com.Kernova.ERP.web.controller;

import com.Kernova.ERP.domain.model.PositionSkillRequirement;
import com.Kernova.ERP.service.PositionSkillRequirementService;
import com.Kernova.ERP.web.dto.PositionSkillRequirementDto;
import com.Kernova.ERP.web.dto.request.PositionSkillRequirementRequest;
import com.Kernova.ERP.web.mapper.PositionSkillRequirementMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/position-skill-requirements")
public class PositionSkillRequirementController {

    private final PositionSkillRequirementService positionSkillRequirementService;
    private final PositionSkillRequirementMapper positionSkillRequirementMapper;

    public PositionSkillRequirementController(
            PositionSkillRequirementService positionSkillRequirementService,
            PositionSkillRequirementMapper positionSkillRequirementMapper) {
        this.positionSkillRequirementService = positionSkillRequirementService;
        this.positionSkillRequirementMapper = positionSkillRequirementMapper;
    }

    @PostMapping
    public ResponseEntity<PositionSkillRequirementDto> createRequirement(
            @Valid @RequestBody PositionSkillRequirementRequest request) {
        PositionSkillRequirement requirement = positionSkillRequirementMapper.toDomain(request);
        PositionSkillRequirement created = positionSkillRequirementService.createRequirement(requirement);
        return ResponseEntity.status(HttpStatus.CREATED).body(positionSkillRequirementMapper.toDto(created));
    }

    @GetMapping("/position/{positionId}")
    public ResponseEntity<List<PositionSkillRequirementDto>> getRequirementsByPosition(
            @PathVariable Long positionId) {
        List<PositionSkillRequirement> requirements = positionSkillRequirementService.getRequirementsByPosition(positionId);
        List<PositionSkillRequirementDto> dtos = requirements.stream()
                .map(positionSkillRequirementMapper::toDto)
                .toList();
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/skill/{skillId}")
    public ResponseEntity<List<PositionSkillRequirementDto>> getRequirementsBySkill(
            @PathVariable Long skillId) {
        List<PositionSkillRequirement> requirements = positionSkillRequirementService.getRequirementsBySkill(skillId);
        List<PositionSkillRequirementDto> dtos = requirements.stream()
                .map(positionSkillRequirementMapper::toDto)
                .toList();
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/mandatory")
    public ResponseEntity<List<PositionSkillRequirementDto>> getMandatoryRequirements() {
        List<PositionSkillRequirement> requirements = positionSkillRequirementService.getMandatoryRequirements();
        List<PositionSkillRequirementDto> dtos = requirements.stream()
                .map(positionSkillRequirementMapper::toDto)
                .toList();
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PositionSkillRequirementDto> getRequirementById(
            @PathVariable Long id) {
        PositionSkillRequirement requirement = positionSkillRequirementService.getById(id);
        return ResponseEntity.ok(positionSkillRequirementMapper.toDto(requirement));
    }

    @GetMapping("/by-position-skill")
    public ResponseEntity<PositionSkillRequirementDto> getByPositionAndSkill(
            @RequestParam Long positionId,
            @RequestParam Long skillId) {
        PositionSkillRequirement requirement = positionSkillRequirementService.getRequirementByPositionAndSkill(positionId, skillId)
                .orElseThrow(() -> new IllegalArgumentException("Position skill requirement not found for position " + positionId + " and skill " + skillId));
        return ResponseEntity.ok(positionSkillRequirementMapper.toDto(requirement));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PositionSkillRequirementDto> updateRequirement(
            @PathVariable Long id,
            @Valid @RequestBody PositionSkillRequirementRequest request) {
        PositionSkillRequirement existing = positionSkillRequirementService.getById(id);

        existing.setRequiredLevel(request.getRequiredLevel());
        existing.setMandatory(request.isMandatory());
        PositionSkillRequirement updated = positionSkillRequirementService.createRequirement(existing);
        return ResponseEntity.ok(positionSkillRequirementMapper.toDto(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRequirement(
            @PathVariable Long id) {
        positionSkillRequirementService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}