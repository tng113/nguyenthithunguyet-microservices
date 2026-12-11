package com.example.appointmentservice.repository;

import com.example.appointmentservice.entity.Appointment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    boolean existsByPatientIdAndDoctorIdAndAppointmentAtAndStatusNot(
            Long patientId, Long doctorId, LocalDateTime appointmentAt, Appointment.Status status);

    List<Appointment> findByStatusAndAppointmentAtBetween(
            Appointment.Status status, LocalDateTime start, LocalDateTime end);

    @Query("""
            select a from Appointment a
            where (:status is null or a.status = :status)
              and (:doctorId is null or a.doctorId = :doctorId)
              and (:patientId is null or a.patientId = :patientId)
              and (:startOfDay is null or a.appointmentAt >= :startOfDay)
              and (:endOfDay is null or a.appointmentAt < :endOfDay)
              and (:keyword is null or lower(coalesce(a.reason, '')) like lower(concat('%', :keyword, '%')))
            order by a.appointmentAt desc
            """)
    List<Appointment> searchList(
            @Param("status") Appointment.Status status,
            @Param("doctorId") Long doctorId,
            @Param("patientId") Long patientId,
            @Param("startOfDay") LocalDateTime startOfDay,
            @Param("endOfDay") LocalDateTime endOfDay,
            @Param("keyword") String keyword);

    @Query("""
            select a from Appointment a
            where (:status is null or a.status = :status)
              and (:doctorId is null or a.doctorId = :doctorId)
              and (:patientId is null or a.patientId = :patientId)
              and (:startOfDay is null or a.appointmentAt >= :startOfDay)
              and (:endOfDay is null or a.appointmentAt < :endOfDay)
              and (:keyword is null or lower(coalesce(a.reason, '')) like lower(concat('%', :keyword, '%')))
            """)
    Page<Appointment> searchPage(
            @Param("status") Appointment.Status status,
            @Param("doctorId") Long doctorId,
            @Param("patientId") Long patientId,
            @Param("startOfDay") LocalDateTime startOfDay,
            @Param("endOfDay") LocalDateTime endOfDay,
            @Param("keyword") String keyword,
            Pageable pageable);
}
