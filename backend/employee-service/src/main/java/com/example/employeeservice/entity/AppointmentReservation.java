package com.example.employeeservice.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "appointment_reservations",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_appointment_reservation_appointment",
                columnNames = "appointment_id"))
public class AppointmentReservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "appointment_id", nullable = false)
    private Long appointmentId;

    @Column(name = "patient_id")
    private Long patientId;

    @Column(name = "doctor_id")
    private Long doctorId;

    @Column(name = "appointment_at")
    private LocalDateTime appointmentAt;

    @Column(length = 255)
    private String reason;

    @ManyToOne
    @JoinColumn(name = "schedule_id")
    private EmployeeSchedule schedule;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status;

    @Column(name = "rejection_reason", length = 500)
    private String rejectionReason;

    @Column(name = "received_at", nullable = false)
    private LocalDateTime receivedAt;

    @PrePersist
    void setReceivedAt() {
        if (receivedAt == null) {
            receivedAt = LocalDateTime.now();
        }
    }

    public enum Status {
        RESERVED, REJECTED, CANCELLED
    }
}
