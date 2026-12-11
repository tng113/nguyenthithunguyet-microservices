package com.example.billingservice.dto;

public record ClinicNotificationEvent(
        String eventType,
        String title,
        String message,
        Long referenceId
) {}
