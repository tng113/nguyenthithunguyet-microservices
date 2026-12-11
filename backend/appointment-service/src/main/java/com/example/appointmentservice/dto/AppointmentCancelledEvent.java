package com.example.appointmentservice.dto;

import jakarta.validation.constraints.NotNull;

public record AppointmentCancelledEvent(
        @NotNull Long appointmentId,
        Long doctorId,
        String reason
) {}
