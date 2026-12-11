package com.example.appointmentservice.dto;

public record ClinicNotificationEvent(
        String eventType,
        String title,
        String message,
        Long referenceId
) {}
