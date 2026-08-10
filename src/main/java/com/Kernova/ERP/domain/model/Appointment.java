package com.Kernova.ERP.domain.model;

import java.time.LocalDateTime;

public class Appointment {
    private Long idAppointment;
    private Long clientId;
    private Long adminId;
    private String subject;
    private String description;
    private LocalDateTime appointmentDate;
    private String location; // Phone, Email, Meeting, WhatsApp, Visit
    private String status; // Pending, Accepted, Refused, Completed
    private LocalDateTime createdAt;

    public Appointment() {}

    public Appointment(Long idAppointment, Long clientId, Long adminId, String subject, String description, LocalDateTime appointmentDate, String location, String status, LocalDateTime createdAt) {
        this.idAppointment = idAppointment;
        this.clientId = clientId;
        this.adminId = adminId;
        this.subject = subject;
        this.description = description;
        this.appointmentDate = appointmentDate;
        this.location = location;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getIdAppointment() { return idAppointment; }
    public void setIdAppointment(Long idAppointment) { this.idAppointment = idAppointment; }

    public Long getClientId() { return clientId; }
    public void setClientId(Long clientId) { this.clientId = clientId; }

    public Long getAdminId() { return adminId; }
    public void setAdminId(Long adminId) { this.adminId = adminId; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDateTime getAppointmentDate() { return appointmentDate; }
    public void setAppointmentDate(LocalDateTime appointmentDate) { this.appointmentDate = appointmentDate; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
