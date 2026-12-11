package com.example.patientservice.repository;

import com.example.patientservice.entity.MedicalRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, Long> {

    Optional<MedicalRecord> findByAppointmentId(Long appointmentId);

    boolean existsByPatient_Id(Long patientId);

    @Query("""
            select m from MedicalRecord m
            where (:patientId is null or m.patient.id = :patientId)
              and (:doctorId is null or m.doctorId = :doctorId)
              and (:appointmentId is null or m.appointmentId = :appointmentId)
              and (:keyword is null
                   or lower(m.diagnosis) like lower(concat('%', :keyword, '%'))
                   or lower(m.symptoms) like lower(concat('%', :keyword, '%'))
                   or lower(m.patient.fullName) like lower(concat('%', :keyword, '%')))
            order by m.examinedAt desc
            """)
    List<MedicalRecord> searchList(
            @Param("patientId") Long patientId,
            @Param("doctorId") Long doctorId,
            @Param("appointmentId") Long appointmentId,
            @Param("keyword") String keyword);

    @Query("""
            select m from MedicalRecord m
            where (:patientId is null or m.patient.id = :patientId)
              and (:doctorId is null or m.doctorId = :doctorId)
              and (:keyword is null
                   or lower(m.diagnosis) like lower(concat('%', :keyword, '%'))
                   or lower(m.symptoms) like lower(concat('%', :keyword, '%'))
                   or lower(m.patient.fullName) like lower(concat('%', :keyword, '%')))
            """)
    Page<MedicalRecord> searchPage(
            @Param("patientId") Long patientId,
            @Param("doctorId") Long doctorId,
            @Param("keyword") String keyword,
            Pageable pageable);
}
