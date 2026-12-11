package com.example.patientservice.dto;

import java.time.LocalDateTime;

public record AppointmentSummaryResponse(
        Long id,
        Long patientId,
        Long doctorId,
        LocalDateTime appointmentAt,
        String reason,
        String status
) {}
