package com.example.employeeservice.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record AppointmentBookedEvent(
        @NotNull @Positive Long appointmentId,
        @NotNull @Positive Long patientId,
        @NotNull @Positive Long doctorId,
        @NotNull LocalDateTime appointmentAt,
        @Size(max = 255) String reason
) {}
