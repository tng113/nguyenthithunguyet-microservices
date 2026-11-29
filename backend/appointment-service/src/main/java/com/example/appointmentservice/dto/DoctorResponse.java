package com.example.appointmentservice.dto;

public record DoctorResponse(
        Long id,
        String fullName,
        String role,
        String specialty,
        boolean active
) {}
