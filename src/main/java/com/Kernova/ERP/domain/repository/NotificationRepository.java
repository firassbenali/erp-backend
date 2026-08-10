package com.Kernova.ERP.domain.repository;

import com.Kernova.ERP.domain.model.Notification;
import java.util.List;

public interface NotificationRepository {
    Notification save(Notification notification);
    List<Notification> findAll();
    List<Notification> findByUserId(Long userId);
    List<Notification> findByClientId(Long clientId);
    Notification findById(Long id);
    void deleteById(Long id);
}
