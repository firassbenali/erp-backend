package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.persistance.entity.NotificationEntity;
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
@DisplayName("JpaNotificationRepository — Integration Tests (PostgreSQL)")
class JpaNotificationRepositoryIntegrationTest {

    @Autowired
    private JpaNotificationRepository notificationRepository;

    private NotificationEntity savedNotification;

    @BeforeEach
    void setUp() {
        NotificationEntity entity = NotificationEntity.builder()
                .userId(1L)
                .clientId(10L)
                .title("Alerte Contrat")
                .message("Le contrat va expirer dans 30 jours")
                .type("CONTRACT")
                .isRead(false)
                .createdAt(LocalDateTime.now())
                .build();
        savedNotification = notificationRepository.save(entity);
    }

    @AfterEach
    void tearDown() {
        notificationRepository.deleteAll();
    }

    @Test
    @DisplayName("save & findById — doit persister la notification")
    void saveAndFindById_shouldPersistNotification() {
        assertThat(savedNotification.getIdNotification()).isNotNull().isPositive();
        assertThat(notificationRepository.findById(savedNotification.getIdNotification())).isPresent();
    }

    @Test
    @DisplayName("findByUserId — doit filtrer par userId")
    void findByUserId_shouldReturnNotifications() {
        List<NotificationEntity> list = notificationRepository.findByUserId(1L);
        assertThat(list).hasSize(1);
        assertThat(list.get(0).getTitle()).isEqualTo("Alerte Contrat");
    }

    @Test
    @DisplayName("findByClientId — doit filtrer par clientId")
    void findByClientId_shouldReturnNotifications() {
        List<NotificationEntity> list = notificationRepository.findByClientId(10L);
        assertThat(list).hasSize(1);
    }
}
