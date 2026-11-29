package com.example.appointmentservice.dto;

import com.example.appointmentservice.entity.Appointment;
import java.time.LocalDateTime;

public record AppointmentResponse(
        Long id,
        Long patientId,
        Long doctorId,
        LocalDateTime appointmentAt,
        String reason,
        Appointment.Status status
) {
    public static AppointmentResponse from(Appointment appointment) {
        return new AppointmentResponse(
                appointment.getId(),
                appointment.getPatientId(),
                appointment.getDoctorId(),
                appointment.getAppointmentAt(),
                appointment.getReason(),
                appointment.getStatus()
        );
    }
}