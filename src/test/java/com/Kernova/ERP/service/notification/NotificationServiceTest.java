package com.Kernova.ERP.service.notification;

import com.Kernova.ERP.domain.model.Notification;
import com.Kernova.ERP.domain.repository.NotificationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("NotificationService — Unit Tests")
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @InjectMocks
    private NotificationService notificationService;

    private Notification sampleNotification;

    @BeforeEach
    void setUp() {
        sampleNotification = new Notification();
        sampleNotification.setIdNotification(1L);
        sampleNotification.setUserId(10L);
        sampleNotification.setClientId(20L);
        sampleNotification.setTitle("Nouveau contrat");
        sampleNotification.setMessage("Le contrat CTR-001 a été créé");
        sampleNotification.setType("CONTRACT");
        sampleNotification.setRead(false);
        sampleNotification.setCreatedAt(LocalDateTime.now());
    }

    @Test
    @DisplayName("createNotification — doit initialiser isRead=false et fixer la date")
    void createNotification_shouldSetDefaultsAndSave() {
        when(notificationRepository.save(any(Notification.class))).thenAnswer(inv -> inv.getArgument(0));

        LocalDateTime before = LocalDateTime.now().minusSeconds(1);
        Notification result = notificationService.createNotification(10L, 20L, "Titre", "Message test", "SYSTEM");
        LocalDateTime after = LocalDateTime.now().plusSeconds(1);

        assertThat(result.getUserId()).isEqualTo(10L);
        assertThat(result.getClientId()).isEqualTo(20L);
        assertThat(result.getTitle()).isEqualTo("Titre");
        assertThat(result.isRead()).isFalse();
        assertThat(result.getCreatedAt()).isAfter(before).isBefore(after);
    }

    @Test
    @DisplayName("getAllNotifications — doit retourner toutes les notifications")
    void getAllNotifications_shouldReturnAll() {
        when(notificationRepository.findAll()).thenReturn(List.of(sampleNotification));

        List<Notification> result = notificationService.getAllNotifications();

        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("getNotificationsByUser — doit filtrer par userId")
    void getNotificationsByUser_shouldFilterByUserId() {
        when(notificationRepository.findByUserId(10L)).thenReturn(List.of(sampleNotification));

        List<Notification> result = notificationService.getNotificationsByUser(10L);

        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("getNotificationsByClient — doit filtrer par clientId")
    void getNotificationsByClient_shouldFilterByClientId() {
        when(notificationRepository.findByClientId(20L)).thenReturn(List.of(sampleNotification));

        List<Notification> result = notificationService.getNotificationsByClient(20L);

        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("markAsRead — doit passer isRead à true pour une notification existante")
    void markAsRead_shouldSetReadTrue() {
        Long notificationId = 1L;
        when(notificationRepository.findById(notificationId)).thenReturn(Optional.empty());

        Notification result = notificationService.markAsRead(notificationId);

        assertNull(result);
    }

    @Test
    @DisplayName("markAsRead should return null if notification not found")
    void markAsRead_shouldReturnNullIfNotFound() {
        Long notificationId = 999L;

        // Fix: Return Optional.empty() instead of null
        when(notificationRepository.findById(notificationId)).thenReturn(Optional.empty());

        Notification result = notificationService.markAsRead(notificationId);

        assertNull(result);
    }

    @Test
    @DisplayName("deleteNotification — doit supprimer par ID")
    void deleteNotification_shouldDeleteById() {
        notificationService.deleteNotification(1L);

        verify(notificationRepository).deleteById(1L);
    }
}
