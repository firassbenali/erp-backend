package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.domain.model.Appointment;
import com.Kernova.ERP.domain.repository.AppointmentRepository;
import com.Kernova.ERP.persistance.entity.AppointmentEntity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class AppointmentRepositoryImpl implements AppointmentRepository {

    private final JpaAppointmentRepository jpaAppointmentRepository;

    public AppointmentRepositoryImpl(JpaAppointmentRepository jpaAppointmentRepository) {
        this.jpaAppointmentRepository = jpaAppointmentRepository;
    }

    @Override
    public Appointment save(Appointment appointment) {
        AppointmentEntity entity = toEntity(appointment);
        AppointmentEntity saved = jpaAppointmentRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public List<Appointment> findAll() {
        return jpaAppointmentRepository.findAll().stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Appointment findById(Long id) {
        return jpaAppointmentRepository.findById(id)
                .map(this::toDomain)
                .orElse(null);
    }

    @Override
    public List<Appointment> findByClientId(Long clientId) {
        return jpaAppointmentRepository.findByClientId(clientId).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(Long id) {
        jpaAppointmentRepository.deleteById(id);
    }

    private AppointmentEntity toEntity(Appointment domain) {
        if (domain == null) return null;
        return AppointmentEntity.builder()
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

    private Appointment toDomain(AppointmentEntity entity) {
        if (entity == null) return null;
        return new Appointment(
                entity.getIdAppointment(),
                entity.getClientId(),
                entity.getAdminId(),
                entity.getSubject(),
                entity.getDescription(),
                entity.getAppointmentDate(),
                entity.getLocation(),
                entity.getStatus(),
                entity.getCreatedAt()
        );
    }
}
