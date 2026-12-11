package com.example.employeeservice.dto;

import com.example.employeeservice.entity.AppointmentReservation;
import com.example.employeeservice.entity.AppointmentReservation.Status;

import java.time.LocalDateTime;

public record AppointmentReservationResponse(
        Long id,
        Long appointmentId,
        Long patientId,
        Long doctorId,
        Long scheduleId,
        LocalDateTime appointmentAt,
        String reason,
        Status status,
        String rejectionReason,
        LocalDateTime receivedAt
) {
    public static AppointmentReservationResponse from(AppointmentReservation reservation) {
        return new AppointmentReservationResponse(
                reservation.getId(),
                reservation.getAppointmentId(),
                reservation.getPatientId(),
                reservation.getDoctorId(),
                reservation.getSchedule() == null ? null : reservation.getSchedule().getId(),
                reservation.getAppointmentAt(),
                reservation.getReason(),
                reservation.getStatus(),
                reservation.getRejectionReason(),
                reservation.getReceivedAt());
    }
}
