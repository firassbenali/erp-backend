package com.Kernova.ERP.web.controller;

import com.Kernova.ERP.domain.model.Appointment;
import com.Kernova.ERP.service.client.AppointmentService;
import com.Kernova.ERP.web.dto.AppointmentDto;
import com.Kernova.ERP.web.mapper.AppointmentMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/clients")
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final AppointmentMapper appointmentMapper;

    public AppointmentController(AppointmentService appointmentService, AppointmentMapper appointmentMapper) {
        this.appointmentService = appointmentService;
        this.appointmentMapper = appointmentMapper;
    }

    // --- APPOINTMENT ENDPOINTS (nested under /api/clients/{clientId}/appointments) ---

    @PostMapping("/{clientId}/appointments")
    public ResponseEntity<AppointmentDto> createAppointment(
            @PathVariable Long clientId,
            @RequestBody AppointmentDto dto) {
        Appointment appointment = appointmentMapper.toDomain(dto);
        Appointment created = appointmentService.createAppointment(clientId, appointment);
        return ResponseEntity.status(HttpStatus.CREATED).body(appointmentMapper.toDto(created));
    }

    @GetMapping("/{clientId}/appointments")
    public ResponseEntity<List<AppointmentDto>> getAppointmentsByClient(@PathVariable Long clientId) {
        List<AppointmentDto> dtos = appointmentService.getAppointmentsByClientId(clientId).stream()
                .map(appointmentMapper::toDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{clientId}/appointments/{appointmentId}")
    public ResponseEntity<AppointmentDto> getAppointmentById(
            @PathVariable Long clientId,
            @PathVariable Long appointmentId) {
        Appointment appointment = appointmentService.getAppointmentById(appointmentId);
        return ResponseEntity.ok(appointmentMapper.toDto(appointment));
    }

    @PutMapping("/{clientId}/appointments/{appointmentId}")
    public ResponseEntity<AppointmentDto> updateAppointment(
            @PathVariable Long clientId,
            @PathVariable Long appointmentId,
            @RequestBody AppointmentDto dto) {
        Appointment appointment = appointmentMapper.toDomain(dto);
        Appointment updated = appointmentService.updateAppointment(appointmentId, appointment);
        return ResponseEntity.ok(appointmentMapper.toDto(updated));
    }

    @PatchMapping("/{clientId}/appointments/{appointmentId}/status")
    public ResponseEntity<AppointmentDto> updateAppointmentStatus(
            @PathVariable Long clientId,
            @PathVariable Long appointmentId,
            @RequestBody Map<String, String> body) {
        String status = body.get("status");
        Appointment updated = appointmentService.updateStatus(appointmentId, status);
        return ResponseEntity.ok(appointmentMapper.toDto(updated));
    }

    @DeleteMapping("/{clientId}/appointments/{appointmentId}")
    public ResponseEntity<Void> deleteAppointment(
            @PathVariable Long clientId,
            @PathVariable Long appointmentId) {
        appointmentService.deleteAppointment(appointmentId);
        return ResponseEntity.noContent().build();
    }

    // --- GLOBAL APPOINTMENT ENDPOINT (all appointments) ---

    @GetMapping("/appointments")
    public ResponseEntity<List<AppointmentDto>> getAllAppointments() {
        List<AppointmentDto> dtos = appointmentService.getAllAppointments().stream()
                .map(appointmentMapper::toDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }
}
