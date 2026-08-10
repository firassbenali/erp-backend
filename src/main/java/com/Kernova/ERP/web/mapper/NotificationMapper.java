package com.Kernova.ERP.web.mapper;

import com.Kernova.ERP.domain.model.Notification;
import com.Kernova.ERP.web.dto.NotificationDto;
import org.springframework.stereotype.Component;

@Component
public class NotificationMapper {

    public NotificationDto toDto(Notification domain) {
        if (domain == null) return null;
        return NotificationDto.builder()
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

    public Notification toDomain(NotificationDto dto) {
        if (dto == null) return null;
        return new Notification(
                dto.getIdNotification(),
                dto.getUserId(),
                dto.getClientId(),
                dto.getTitle(),
                dto.getMessage(),
                dto.getType(),
                dto.isRead(),
                dto.getCreatedAt()
        );
    }
}
