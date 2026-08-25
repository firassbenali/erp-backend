package com.Kernova.ERP.web.controller;

import com.Kernova.ERP.domain.model.Department;
import com.Kernova.ERP.service.department.DepartmentService;
import com.Kernova.ERP.web.dto.DepartmentDto;
import com.Kernova.ERP.web.mapper.DepartmentMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    private final DepartmentService departmentService;
    private final DepartmentMapper departmentMapper;

    public DepartmentController(
            DepartmentService departmentService,
            DepartmentMapper departmentMapper) {

        this.departmentService = departmentService;
        this.departmentMapper = departmentMapper;
    }

    @PostMapping
    public ResponseEntity<DepartmentDto> create(
            @RequestBody DepartmentDto dto) {

        Department department = new Department();

        department.setName(dto.name());

        Department created =
                departmentService.createDepartment(department);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new DepartmentDto(
                        created.getId(),
                        created.getName()
                ));
    }

    @GetMapping
    public ResponseEntity<List<DepartmentDto>> getAll() {

        List<DepartmentDto> departments =
                departmentService.getAllDepartments()
                        .stream()
                        .map(department ->
                                new DepartmentDto(
                                        department.getId(),
                                        department.getName()
                                )
                        )
                        .toList();

        return ResponseEntity.ok(departments);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DepartmentDto> getById(
            @PathVariable Long id) {

        Department department =
                departmentService.getDepartmentById(id);

        return ResponseEntity.ok(
                new DepartmentDto(
                        department.getId(),
                        department.getName()
                )
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<DepartmentDto> update(
            @PathVariable Long id,
            @RequestBody DepartmentDto dto) {

        Department department = new Department();

        department.setName(dto.name());

        Department updated =
                departmentService.updateDepartment(
                        id,
                        department
                );

        return ResponseEntity.ok(
                new DepartmentDto(
                        updated.getId(),
                        updated.getName()
                )
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id) {

        departmentService.deleteDepartment(id);

        return ResponseEntity.noContent().build();
    }
}
