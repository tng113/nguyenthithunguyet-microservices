package com.example.patientservice.dto;

import com.example.patientservice.entity.MedicalRecord;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MedicalRecordResponse(
        Long id,
        Long appointmentId,
        Long patientId,
        String patientCode,
        String patientName,
        Long doctorId,
        String symptoms,
        String diagnosis,
        String prescription,
        String doctorNotes,
        BigDecimal consultationFee,
        BigDecimal medicineFee,
        LocalDateTime examinedAt
) {
    public static MedicalRecordResponse from(MedicalRecord record) {
        return new MedicalRecordResponse(
                record.getId(),
                record.getAppointmentId(),
                record.getPatient().getId(),
                record.getPatient().getPatientCode(),
                record.getPatient().getFullName(),
                record.getDoctorId(),
                record.getSymptoms(),
                record.getDiagnosis(),
                record.getPrescription(),
                record.getDoctorNotes(),
                record.getConsultationFee(),
                record.getMedicineFee(),
                record.getExaminedAt()
        );
    }
}
