package com.example.employeeservice.repository;

import com.example.employeeservice.entity.AppointmentReservation;
import com.example.employeeservice.entity.AppointmentReservation.Status;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AppointmentReservationRepository
        extends JpaRepository<AppointmentReservation, Long> {

    Optional<AppointmentReservation> findByAppointmentId(Long appointmentId);

    List<AppointmentReservation> findAllByOrderByReceivedAtDesc();

    long countBySchedule_IdAndStatus(Long scheduleId, Status status);
}
