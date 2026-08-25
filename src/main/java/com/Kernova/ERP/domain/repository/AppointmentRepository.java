package com.Kernova.ERP.domain.repository;

import com.Kernova.ERP.domain.model.Appointment;
import java.util.List;

public interface AppointmentRepository {
    Appointment save(Appointment appointment);
    List<Appointment> findAll();
    Appointment findById(Long id);
    List<Appointment> findByClientId(Long clientId);
    void deleteById(Long id);
}
