package com.Kernova.ERP.domain.repository;

import com.Kernova.ERP.domain.model.Notification;
import java.util.List;
import java.util.Optional;

public interface NotificationRepository {

    Notification save(Notification notification);

    Optional<Notification> findById(Long id);

    List<Notification> findAll();
    List<Notification> findByUserId(Long userId);
    List<Notification> findByClientId(Long clientId);
    void deleteById(Long id);
}
