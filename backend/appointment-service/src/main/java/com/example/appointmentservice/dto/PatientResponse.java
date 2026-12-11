package com.example.appointmentservice.dto;

public record PatientResponse(
        Long id,
        String patientCode,
        String fullName,
        String phone,
        String email,
        boolean active
) {}
