package com.Kernova.ERP.service.client;

import com.Kernova.ERP.domain.model.Appointment;
import com.Kernova.ERP.domain.repository.AppointmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for AppointmentService.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AppointmentService — Unit Tests")
class AppointmentServiceTest {

    @Mock
    private AppointmentRepository appointmentRepository;

    @InjectMocks
    private AppointmentService appointmentService;

    private Appointment sampleAppointment;

    @BeforeEach
    void setUp() {
        sampleAppointment = new Appointment();
        sampleAppointment.setIdAppointment(1L);
        sampleAppointment.setClientId(42L);
        sampleAppointment.setAdminId(1L);
        sampleAppointment.setSubject("Présentation ERP");
        sampleAppointment.setLocation("Meeting");
        sampleAppointment.setStatus("Pending");
        sampleAppointment.setAppointmentDate(LocalDateTime.now().plusDays(3));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // createAppointment
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("createAppointment — doit attacher le clientId, mettre status=Pending et createdAt")
    void createAppointment_shouldSetClientIdStatusAndCreatedAt() {
        when(appointmentRepository.save(any(Appointment.class))).thenAnswer(inv -> inv.getArgument(0));

        Appointment input = new Appointment();
        input.setAdminId(1L);
        input.setSubject("Demo ERP");
        input.setLocation("Phone");
        // Pas de status → doit être "Pending"

        LocalDateTime before = LocalDateTime.now().minusSeconds(1);
        Appointment result = appointmentService.createAppointment(42L, input);
        LocalDateTime after = LocalDateTime.now().plusSeconds(1);

        assertThat(result.getClientId()).isEqualTo(42L);
        assertThat(result.getStatus()).isEqualTo("Pending");
        assertThat(result.getCreatedAt()).isAfter(before).isBefore(after);
    }

    @Test
    @DisplayName("createAppointment — doit conserver le statut fourni s'il n'est pas vide")
    void createAppointment_shouldKeepProvidedStatus() {
        when(appointmentRepository.save(any(Appointment.class))).thenAnswer(inv -> inv.getArgument(0));

        Appointment input = new Appointment();
        input.setStatus("Accepted");
        input.setSubject("Réunion");

        Appointment result = appointmentService.createAppointment(42L, input);

        assertThat(result.getStatus()).isEqualTo("Accepted");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // getAppointmentById
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("getAppointmentById — doit retourner le rendez-vous existant")
    void getAppointmentById_shouldReturnAppointment() {
        when(appointmentRepository.findById(1L)).thenReturn(sampleAppointment);

        Appointment result = appointmentService.getAppointmentById(1L);

        assertThat(result.getSubject()).isEqualTo("Présentation ERP");
        assertThat(result.getClientId()).isEqualTo(42L);
    }

    @Test
    @DisplayName("getAppointmentById — doit lever une exception si introuvable")
    void getAppointmentById_shouldThrowIfNotFound() {
        when(appointmentRepository.findById(999L)).thenReturn(null);

        assertThatThrownBy(() -> appointmentService.getAppointmentById(999L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("999");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // getAppointmentsByClientId
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("getAppointmentsByClientId — doit retourner les RDV du client")
    void getAppointmentsByClientId_shouldReturnList() {
        Appointment a2 = new Appointment();
        a2.setIdAppointment(2L);
        a2.setClientId(42L);
        a2.setSubject("Suivi contrat");

        when(appointmentRepository.findByClientId(42L)).thenReturn(List.of(sampleAppointment, a2));

        List<Appointment> result = appointmentService.getAppointmentsByClientId(42L);

        assertThat(result).hasSize(2);
        assertThat(result).extracting(Appointment::getSubject)
                .containsExactlyInAnyOrder("Présentation ERP", "Suivi contrat");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // updateStatus
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("updateStatus — doit changer le statut du rendez-vous")
    void updateStatus_shouldChangeStatus() {
        when(appointmentRepository.findById(1L)).thenReturn(sampleAppointment);
        when(appointmentRepository.save(any(Appointment.class))).thenAnswer(inv -> inv.getArgument(0));

        Appointment result = appointmentService.updateStatus(1L, "Completed");

        assertThat(result.getStatus()).isEqualTo("Completed");
        verify(appointmentRepository, times(1)).save(sampleAppointment);
    }

    @Test
    @DisplayName("updateStatus — doit lever une exception si RDV introuvable")
    void updateStatus_shouldThrowIfNotFound() {
        when(appointmentRepository.findById(99L)).thenReturn(null);

        assertThatThrownBy(() -> appointmentService.updateStatus(99L, "Completed"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // updateAppointment
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("updateAppointment — doit mettre à jour tous les champs modifiables")
    void updateAppointment_shouldUpdateFields() {
        when(appointmentRepository.findById(1L)).thenReturn(sampleAppointment);
        when(appointmentRepository.save(any(Appointment.class))).thenAnswer(inv -> inv.getArgument(0));

        Appointment updatedData = new Appointment();
        updatedData.setSubject("Nouveau sujet");
        updatedData.setDescription("Nouvelle description");
        updatedData.setLocation("WhatsApp");
        updatedData.setStatus("Accepted");
        updatedData.setAdminId(5L);
        updatedData.setAppointmentDate(LocalDateTime.now().plusDays(7));

        Appointment result = appointmentService.updateAppointment(1L, updatedData);

        assertThat(result.getSubject()).isEqualTo("Nouveau sujet");
        assertThat(result.getLocation()).isEqualTo("WhatsApp");
        assertThat(result.getStatus()).isEqualTo("Accepted");
        assertThat(result.getAdminId()).isEqualTo(5L);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // deleteAppointment
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("deleteAppointment — doit appeler deleteById si RDV existant")
    void deleteAppointment_shouldCallDelete() {
        when(appointmentRepository.findById(1L)).thenReturn(sampleAppointment);

        appointmentService.deleteAppointment(1L);

        verify(appointmentRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("deleteAppointment — doit lever une exception si RDV introuvable")
    void deleteAppointment_shouldThrowIfNotFound() {
        when(appointmentRepository.findById(99L)).thenReturn(null);

        assertThatThrownBy(() -> appointmentService.deleteAppointment(99L))
                .isInstanceOf(IllegalArgumentException.class);

        verify(appointmentRepository, never()).deleteById(any());
    }
}
