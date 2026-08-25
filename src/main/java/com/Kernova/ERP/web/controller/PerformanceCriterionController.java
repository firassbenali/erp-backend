package com.Kernova.ERP.web.controller;

import com.Kernova.ERP.domain.model.PerformanceCriterion;
import com.Kernova.ERP.service.performance.PerformanceService;
import com.Kernova.ERP.web.dto.request.SavePerformanceCriterionRequest;
import com.Kernova.ERP.web.dto.response.PerformanceCriterionResponse;
import com.Kernova.ERP.web.mapper.PerformanceMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/performance-criteria")
public class PerformanceCriterionController {

    private final PerformanceService performanceService;
    private final PerformanceMapper performanceMapper;

    public PerformanceCriterionController(PerformanceService performanceService, PerformanceMapper performanceMapper) {
        this.performanceService = performanceService;
        this.performanceMapper = performanceMapper;
    }

    @GetMapping
    public ResponseEntity<List<PerformanceCriterionResponse>> getCriteria(
            @RequestParam(name = "activeOnly", defaultValue = "false") boolean activeOnly) {
        List<PerformanceCriterionResponse> criteria = performanceService.getCriteria(activeOnly)
                .stream()
                .map(performanceMapper::toCriterionDto)
                .toList();
        return ResponseEntity.ok(criteria);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PerformanceCriterionResponse> create(@Valid @RequestBody SavePerformanceCriterionRequest request) {
        PerformanceCriterion created = performanceService.createCriterion(
                request.getName(), request.getDescription(), request.getWeight(), request.isActive());
        return ResponseEntity.status(HttpStatus.CREATED).body(performanceMapper.toCriterionDto(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PerformanceCriterionResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody SavePerformanceCriterionRequest request) {
        PerformanceCriterion updated = performanceService.updateCriterion(
                id, request.getName(), request.getDescription(), request.getWeight(), request.isActive());
        return ResponseEntity.ok(performanceMapper.toCriterionDto(updated));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        performanceService.deleteCriterion(id);
        return ResponseEntity.noContent().build();
    }
}
