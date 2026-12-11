package com.example.appointmentservice.dto;

import java.time.LocalDateTime;

public record AppointmentBookedEvent(
        Long appointmentId,
        Long patientId,
        Long doctorId,
        LocalDateTime appointmentAt,
        String reason
) {}
