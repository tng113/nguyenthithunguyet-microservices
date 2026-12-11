package com.example.appointmentservice.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MedicalRecordCreatedEvent(
        Long recordId,
        Long appointmentId,
        Long patientId,
        Long doctorId,
        BigDecimal consultationFee,
        BigDecimal medicineFee,
        String diagnosis,
        LocalDateTime examinedAt
) {}
