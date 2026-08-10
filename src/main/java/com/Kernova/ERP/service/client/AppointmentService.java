package com.Kernova.ERP.service.client;

import com.Kernova.ERP.domain.model.Appointment;
import com.Kernova.ERP.domain.repository.AppointmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;

    public AppointmentService(AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }

    @Transactional
    public Appointment createAppointment(Long clientId, Appointment appointment) {
        appointment.setClientId(clientId);
        appointment.setCreatedAt(LocalDateTime.now());
        if (appointment.getStatus() == null || appointment.getStatus().isBlank()) {
            appointment.setStatus("Pending");
        }
        return appointmentRepository.save(appointment);
    }

    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }

    public Appointment getAppointmentById(Long id) {
        Appointment appointment = appointmentRepository.findById(id);
        if (appointment == null) {
            throw new IllegalArgumentException("Appointment not found with id: " + id);
        }
        return appointment;
    }

    public List<Appointment> getAppointmentsByClientId(Long clientId) {
        return appointmentRepository.findByClientId(clientId);
    }

    @Transactional
    public Appointment updateAppointment(Long id, Appointment updated) {
        Appointment existing = getAppointmentById(id);
        existing.setSubject(updated.getSubject());
        existing.setDescription(updated.getDescription());
        existing.setAppointmentDate(updated.getAppointmentDate());
        existing.setLocation(updated.getLocation());
        existing.setStatus(updated.getStatus());
        existing.setAdminId(updated.getAdminId());
        return appointmentRepository.save(existing);
    }

    @Transactional
    public Appointment updateStatus(Long id, String status) {
        Appointment existing = getAppointmentById(id);
        existing.setStatus(status);
        return appointmentRepository.save(existing);
    }

    @Transactional
    public void deleteAppointment(Long id) {
        getAppointmentById(id); // Ensures appointment exists
        appointmentRepository.deleteById(id);
    }
}
