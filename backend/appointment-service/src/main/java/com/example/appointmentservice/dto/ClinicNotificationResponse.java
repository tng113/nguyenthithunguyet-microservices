package com.example.appointmentservice.dto;

import com.example.appointmentservice.entity.ClinicNotification;

import java.time.LocalDateTime;

public record ClinicNotificationResponse(
        Long id,
        String eventType,
        String title,
        String message,
        Long referenceId,
        boolean read,
        LocalDateTime createdAt
) {
    public static ClinicNotificationResponse from(ClinicNotification notification) {
        return new ClinicNotificationResponse(
                notification.getId(),
                notification.getEventType(),
                notification.getTitle(),
                notification.getMessage(),
                notification.getReferenceId(),
                notification.isRead(),
                notification.getCreatedAt()
        );
    }
}
