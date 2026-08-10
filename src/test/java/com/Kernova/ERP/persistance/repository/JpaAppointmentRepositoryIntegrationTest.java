package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.persistance.entity.AppointmentEntity;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@TestPropertySource(locations = "classpath:application-test.properties")
@DisplayName("JpaAppointmentRepository — Integration Tests (PostgreSQL)")
class JpaAppointmentRepositoryIntegrationTest {

    @Autowired
    private JpaAppointmentRepository appointmentRepository;

    private AppointmentEntity savedAppointment;

    @BeforeEach
    void setUp() {
        AppointmentEntity entity = AppointmentEntity.builder()
                .clientId(10L)
                .adminId(1L)
                .subject("Réunion de cadrage ERP")
                .location("Paris / Teams")
                .status("Pending")
                .appointmentDate(LocalDateTime.now().plusDays(2))
                .createdAt(LocalDateTime.now())
                .build();
        savedAppointment = appointmentRepository.save(entity);
    }

    @AfterEach
    void tearDown() {
        appointmentRepository.deleteAll();
    }

    @Test
    @DisplayName("save & findById — doit persister le rendez-vous")
    void saveAndFindById_shouldPersistAppointment() {
        assertThat(savedAppointment.getIdAppointment()).isNotNull().isPositive();
        assertThat(appointmentRepository.findById(savedAppointment.getIdAppointment())).isPresent();
    }

    @Test
    @DisplayName("findByClientId — doit filtrer par clientId")
    void findByClientId_shouldReturnAppointments() {
        List<AppointmentEntity> list = appointmentRepository.findByClientId(10L);
        assertThat(list).hasSize(1);
        assertThat(list.get(0).getSubject()).isEqualTo("Réunion de cadrage ERP");
    }

    @Test
    @DisplayName("findByAdminId — doit filtrer par adminId")
    void findByAdminId_shouldReturnAppointments() {
        List<AppointmentEntity> list = appointmentRepository.findByAdminId(1L);
        assertThat(list).hasSize(1);
    }

    @Test
    @DisplayName("findByStatus — doit filtrer par status")
    void findByStatus_shouldReturnAppointments() {
        List<AppointmentEntity> list = appointmentRepository.findByStatus("Pending");
        assertThat(list).hasSize(1);
    }
}
