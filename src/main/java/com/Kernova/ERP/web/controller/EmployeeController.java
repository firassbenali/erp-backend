package com.Kernova.ERP.web.controller;

import com.Kernova.ERP.domain.model.Employee;
import com.Kernova.ERP.service.employee.EmployeeService;
import com.Kernova.ERP.web.dto.EmployeeDto;
import com.Kernova.ERP.web.dto.request.CreateEmployeeRequest;
import com.Kernova.ERP.web.dto.request.UpdateEmployeeRequest;
import com.Kernova.ERP.web.mapper.EmployeeMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;
    private final EmployeeMapper employeeMapper;

    public EmployeeController(EmployeeService employeeService, EmployeeMapper employeeMapper) {
        this.employeeService = employeeService;
        this.employeeMapper = employeeMapper;
    }

    @PostMapping
    public ResponseEntity<EmployeeDto> createEmployee(@Valid @RequestBody CreateEmployeeRequest request) {
        Employee created = employeeService.createEmployee(
                request.getUserId(),
                request.getDepartmentId(),
                request.getPositionId(),
                request.getPhone(),
                request.getHireDate(),
                request.getAvailability()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(employeeMapper.toDto(created));
    }

    @GetMapping
    public ResponseEntity<List<EmployeeDto>> getAllEmployees() {
        List<EmployeeDto> employees = employeeService.getAllEmployees()
                .stream()
                .map(employeeMapper::toDto)
                .toList();
        return ResponseEntity.ok(employees);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmployeeDto> getEmployeeById(@PathVariable Long id) {
        Employee employee = employeeService.getEmployeeById(id);
        return ResponseEntity.ok(employeeMapper.toDto(employee));
    }

    @GetMapping("/department/{departmentId}")
    public ResponseEntity<List<EmployeeDto>> getEmployeesByDepartment(@PathVariable Long departmentId) {
        List<EmployeeDto> employees = employeeService.getEmployeesByDepartment(departmentId)
                .stream()
                .map(employeeMapper::toDto)
                .toList();
        return ResponseEntity.ok(employees);
    }

    @GetMapping("/position/{positionId}")
    public ResponseEntity<List<EmployeeDto>> getEmployeesByPosition(@PathVariable Long positionId) {
        List<EmployeeDto> employees = employeeService.getEmployeesByPosition(positionId)
                .stream()
                .map(employeeMapper::toDto)
                .toList();
        return ResponseEntity.ok(employees);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EmployeeDto> updateEmployee(@PathVariable Long id, @Valid @RequestBody UpdateEmployeeRequest request) {
        Employee updated = employeeService.updateEmployee(
                id,
                request.getDepartmentId(),
                request.getPositionId(),
                request.getPhone(),
                request.getHireDate(),
                request.getAvailability()
        );
        return ResponseEntity.ok(employeeMapper.toDto(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEmployee(@PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return ResponseEntity.noContent().build();
    }
}
