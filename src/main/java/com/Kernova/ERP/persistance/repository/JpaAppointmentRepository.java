package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.persistance.entity.AppointmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JpaAppointmentRepository extends JpaRepository<AppointmentEntity, Long> {
    List<AppointmentEntity> findByClientId(Long clientId);
    List<AppointmentEntity> findByAdminId(Long adminId);
    List<AppointmentEntity> findByStatus(String status);
}
