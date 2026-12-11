package com.example.patientservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "medical_records",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_medical_record_appointment",
                columnNames = "appointment_id"))
public class MedicalRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Positive
    @Column(name = "appointment_id", nullable = false)
    private Long appointmentId;

    @NotNull
    @ManyToOne(optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @NotNull
    @Positive
    @Column(name = "doctor_id", nullable = false)
    private Long doctorId;

    @NotBlank
    @Size(max = 500)
    @Column(nullable = false, length = 500)
    private String symptoms;

    @NotBlank
    @Size(max = 500)
    @Column(nullable = false, length = 500)
    private String diagnosis;

    @Size(max = 1000)
    @Column(length = 1000)
    private String prescription;

    @Size(max = 500)
    @Column(name = "doctor_notes", length = 500)
    private String doctorNotes;

    @NotNull
    @PositiveOrZero
    @Column(name = "consultation_fee", nullable = false, precision = 12, scale = 2)
    private BigDecimal consultationFee = new BigDecimal("200000.00");

    @NotNull
    @PositiveOrZero
    @Column(name = "medicine_fee", nullable = false, precision = 12, scale = 2)
    private BigDecimal medicineFee = BigDecimal.ZERO;

    @Column(name = "examined_at", nullable = false)
    private LocalDateTime examinedAt;

    @PrePersist
    void onCreate() {
        if (examinedAt == null) {
            examinedAt = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(Long appointmentId) {
        this.appointmentId = appointmentId;
    }

    public Patient getPatient() {
        return patient;
    }

    public void setPatient(Patient patient) {
        this.patient = patient;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public String getSymptoms() {
        return symptoms;
    }

    public void setSymptoms(String symptoms) {
        this.symptoms = symptoms;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
    }

    public String getPrescription() {
        return prescription;
    }

    public void setPrescription(String prescription) {
        this.prescription = prescription;
    }

    public String getDoctorNotes() {
        return doctorNotes;
    }

    public void setDoctorNotes(String doctorNotes) {
        this.doctorNotes = doctorNotes;
    }

    public BigDecimal getConsultationFee() {
        return consultationFee;
    }

    public void setConsultationFee(BigDecimal consultationFee) {
        this.consultationFee = consultationFee;
    }

    public BigDecimal getMedicineFee() {
        return medicineFee;
    }

    public void setMedicineFee(BigDecimal medicineFee) {
        this.medicineFee = medicineFee;
    }

    public LocalDateTime getExaminedAt() {
        return examinedAt;
    }
}
