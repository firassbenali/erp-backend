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
    private final ProjectMapper projectMapper;

    public NotificationRepositoryImpl(JpaNotificationRepository jpaNotificationRepository, ProjectMapper projectMapper) {
        this.jpaNotificationRepository = jpaNotificationRepository;
        this.projectMapper = projectMapper;
    }

    @Override
    public Notification save(Notification notification) {
        NotificationEntity entity = projectMapper.toEntity(notification);
        NotificationEntity saved = jpaNotificationRepository.save(entity);
        return projectMapper.toDomain(saved);
    }

    @Override
    public Optional<Notification> findById(Long id) {
        return jpaNotificationRepository.findById(id).map(projectMapper::toDomain);
    }

    @Override
    public List<Notification> findAll() {
        return jpaNotificationRepository.findAll()
                .stream()
                .map(projectMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(Long id) {
        jpaNotificationRepository.deleteById(id);
    }
}
