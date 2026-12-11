package com.example.billingservice.dto;

import java.time.LocalDateTime;

public record AppointmentSummaryResponse(
        Long id,
        Long patientId,
        Long doctorId,
        LocalDateTime appointmentAt,
        String status
) {}
