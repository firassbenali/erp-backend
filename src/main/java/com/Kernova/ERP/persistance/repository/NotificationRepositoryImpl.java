package com.Kernova.ERP.persistance.repository;

import com.Kernova.ERP.domain.model.Notification;
import com.Kernova.ERP.domain.repository.NotificationRepository;
import com.Kernova.ERP.persistance.entity.NotificationEntity;
import com.Kernova.ERP.web.mapper.ProjectMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class NotificationRepositoryImpl implements NotificationRepository {

    private final JpaNotificationRepository jpaNotificationRepository;

    public NotificationRepositoryImpl(JpaNotificationRepository jpaNotificationRepository) {
        this.jpaNotificationRepository = jpaNotificationRepository;
    }

    @Override
    public Notification save(Notification notification) {
        NotificationEntity entity = toEntity(notification);
        NotificationEntity saved = jpaNotificationRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public List<Notification> findAll() {
        return jpaNotificationRepository.findAll().stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Notification> findById(Long id) {
        return jpaNotificationRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Notification> findByUserId(Long userId) {
        return jpaNotificationRepository.findByUserId(userId).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Notification> findByClientId(Long clientId) {
        return jpaNotificationRepository.findByClientId(clientId).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(Long id) {
        jpaNotificationRepository.deleteById(id);
    }

    private NotificationEntity toEntity(Notification domain) {
        if (domain == null) return null;
        return NotificationEntity.builder()
                .idNotification(domain.getIdNotification())
                .userId(domain.getUserId())
                .clientId(domain.getClientId())
                .title(domain.getTitle())
                .message(domain.getMessage())
                .type(domain.getType())
                .isRead(domain.isRead())
                .createdAt(domain.getCreatedAt())
                .build();
    }

    private Notification toDomain(NotificationEntity entity) {
        if (entity == null) return null;
        return new Notification(
                entity.getIdNotification(),
                entity.getUserId(),
                entity.getClientId(),
                entity.getTitle(),
                entity.getMessage(),
                entity.getType(),
                entity.getIsRead() != null ? entity.getIsRead() : false,
                entity.getCreatedAt()
        );
    }
}
