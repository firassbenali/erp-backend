package com.Kernova.ERP.web.mapper;

import com.Kernova.ERP.domain.model.Appointment;
import com.Kernova.ERP.web.dto.AppointmentDto;
import org.springframework.stereotype.Component;

@Component
public class AppointmentMapper {

    public AppointmentDto toDto(Appointment domain) {
        if (domain == null) return null;
        return AppointmentDto.builder()
                .idAppointment(domain.getIdAppointment())
                .clientId(domain.getClientId())
                .adminId(domain.getAdminId())
                .subject(domain.getSubject())
                .description(domain.getDescription())
                .appointmentDate(domain.getAppointmentDate())
                .location(domain.getLocation())
                .status(domain.getStatus())
                .createdAt(domain.getCreatedAt())
                .build();
    }

    public Appointment toDomain(AppointmentDto dto) {
        if (dto == null) return null;
        return new Appointment(
                dto.getIdAppointment(),
                dto.getClientId(),
                dto.getAdminId(),
                dto.getSubject(),
                dto.getDescription(),
                dto.getAppointmentDate(),
                dto.getLocation(),
                dto.getStatus(),
                dto.getCreatedAt()
        );
    }
}
