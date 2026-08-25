package com.Kernova.ERP.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentDto {
    private Long idAppointment;
    private Long clientId;
    private Long adminId;
    private String subject;
    private String description;
    private LocalDateTime appointmentDate;
    private String location; // Phone, Email, Meeting, WhatsApp, Visit
    private String status;   // Pending, Accepted, Refused, Completed
    private LocalDateTime createdAt;
}
