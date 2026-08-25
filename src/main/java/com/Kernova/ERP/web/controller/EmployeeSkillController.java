package com.Kernova.ERP.web.controller;

import com.Kernova.ERP.domain.model.EmployeeSkill;
import com.Kernova.ERP.service.employeeskill.EmployeeSkillService;
import com.Kernova.ERP.web.dto.EmployeeSkillDto;
import com.Kernova.ERP.web.dto.request.CreateEmployeeSkillRequest;
import com.Kernova.ERP.web.dto.request.UpdateEmployeeSkillRequest;
import com.Kernova.ERP.web.mapper.EmployeeSkillMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employees/{employeeId}/skills")
public class EmployeeSkillController {

    private final EmployeeSkillService employeeSkillService;
    private final EmployeeSkillMapper employeeSkillMapper;

    public EmployeeSkillController(EmployeeSkillService employeeSkillService, EmployeeSkillMapper employeeSkillMapper) {
        this.employeeSkillService = employeeSkillService;
        this.employeeSkillMapper = employeeSkillMapper;
    }

    @PostMapping
    public ResponseEntity<EmployeeSkillDto> assignSkill(
            @PathVariable Long employeeId,
            @Valid @RequestBody CreateEmployeeSkillRequest request) {
        EmployeeSkill assigned = employeeSkillService.assignSkill(
                employeeId,
                request.getSkillId(),
                request.getLevel()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(employeeSkillMapper.toDto(assigned));
    }

    @PostMapping("/details")
    public ResponseEntity<EmployeeSkillDto> assignSkillWithDetails(
            @PathVariable Long employeeId,
            @Valid @RequestBody CreateEmployeeSkillRequest request) {
        EmployeeSkill assigned = employeeSkillService.assignSkillWithDetails(
                employeeId,
                request.getSkillId(),
                request.getLevel(),
                request.getTargetLevel(),
                request.getYearsOfExperience()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(employeeSkillMapper.toDto(assigned));
    }

    @GetMapping
    public ResponseEntity<List<EmployeeSkillDto>> getEmployeeSkills(@PathVariable Long employeeId) {
        List<EmployeeSkillDto> skills = employeeSkillService.getSkillsByEmployeeId(employeeId)
                .stream()
                .map(employeeSkillMapper::toDto)
                .toList();
        return ResponseEntity.ok(skills);
    }

    @PutMapping("/{skillId}")
    public ResponseEntity<EmployeeSkillDto> updateSkillLevel(
            @PathVariable Long employeeId,
            @PathVariable Long skillId,
            @Valid @RequestBody UpdateEmployeeSkillRequest request) {
        EmployeeSkill updated = employeeSkillService.updateSkillLevelWithDetails(
                employeeId,
                skillId,
                request.getLevel(),
                request.getTargetLevel(),
                request.getYearsOfExperience()
        );
        return ResponseEntity.ok(employeeSkillMapper.toDto(updated));
    }

    @DeleteMapping("/{skillId}")
    public ResponseEntity<Void> removeSkillFromEmployee(
            @PathVariable Long employeeId,
            @PathVariable Long skillId) {
        employeeSkillService.removeSkillFromEmployee(employeeId, skillId);
        return ResponseEntity.noContent().build();
    }
}