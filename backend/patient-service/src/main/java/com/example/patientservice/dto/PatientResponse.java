package com.example.patientservice.dto;

import com.example.patientservice.entity.Patient;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record PatientResponse(
        Long id,
        String patientCode,
        String fullName,
        String phone,
        String email,
        LocalDate dateOfBirth,
        Patient.Gender gender,
        String address,
        String medicalHistory,
        boolean active,
        LocalDateTime createdAt
) {
    public static PatientResponse from(Patient patient) {
        return new PatientResponse(
                patient.getId(),
                patient.getPatientCode(),
                patient.getFullName(),
                patient.getPhone(),
                patient.getEmail(),
                patient.getDateOfBirth(),
                patient.getGender(),
                patient.getAddress(),
                patient.getMedicalHistory(),
                patient.isActive(),
                patient.getCreatedAt()
        );
    }
}
