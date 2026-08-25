package com.Kernova.ERP.web.controller;

import com.Kernova.ERP.domain.model.Position;
import com.Kernova.ERP.service.Position.PositionService;
import com.Kernova.ERP.web.dto.PositionDto;
import com.Kernova.ERP.web.dto.request.CreatePositionRequest;
import com.Kernova.ERP.web.dto.request.UpdatePositionRequest;
import com.Kernova.ERP.web.mapper.PositionMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/positions")
public class PositionController {

    private final PositionService positionService;
    private final PositionMapper positionMapper;

    public PositionController(PositionService positionService, PositionMapper positionMapper) {
        this.positionService = positionService;
        this.positionMapper = positionMapper;
    }

    @PostMapping
    public ResponseEntity<PositionDto> createPosition(@Valid @RequestBody CreatePositionRequest request) {
        Position position = positionMapper.toDomain(request);
        Position created = positionService.createPosition(position);
        return ResponseEntity.status(HttpStatus.CREATED).body(positionMapper.toDto(created));
    }

    @GetMapping
    public ResponseEntity<List<PositionDto>> getAllPositions() {
        List<PositionDto> positions = positionService.getAllPositions()
                .stream()
                .map(positionMapper::toDto)
                .toList();
        return ResponseEntity.ok(positions);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PositionDto> getPositionById(@PathVariable Long id) {
        Position position = positionService.getPositionById(id);
        return ResponseEntity.ok(positionMapper.toDto(position));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PositionDto> updatePosition(@PathVariable Long id, @Valid @RequestBody UpdatePositionRequest request) {
        Position updated = positionService.updatePosition(id, positionMapper.toDomain(request));
        return ResponseEntity.ok(positionMapper.toDto(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePosition(@PathVariable Long id) {
        positionService.deletePosition(id);
        return ResponseEntity.noContent().build();
    }
}
