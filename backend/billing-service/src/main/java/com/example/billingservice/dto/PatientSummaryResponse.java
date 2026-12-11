package com.example.billingservice.dto;

public record PatientSummaryResponse(
        Long id,
        String patientCode,
        String fullName,
        String phone,
        boolean active
) {}
