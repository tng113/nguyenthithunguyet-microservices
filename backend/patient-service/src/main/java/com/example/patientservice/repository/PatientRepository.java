package com.example.patientservice.repository;

import com.example.patientservice.entity.Patient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PatientRepository extends JpaRepository<Patient, Long> {

    Optional<Patient> findByPhone(String phone);

    Optional<Patient> findByPatientCode(String patientCode);

    @Query("""
            select p from Patient p
            where (:keyword is null
                   or lower(p.fullName) like lower(concat('%', :keyword, '%'))
                   or lower(p.patientCode) like lower(concat('%', :keyword, '%'))
                   or p.phone like concat('%', :keyword, '%'))
              and (:active is null or p.active = :active)
            order by p.id desc
            """)
    List<Patient> searchList(@Param("keyword") String keyword, @Param("active") Boolean active);

    @Query("""
            select p from Patient p
            where (:keyword is null
                   or lower(p.fullName) like lower(concat('%', :keyword, '%'))
                   or lower(p.patientCode) like lower(concat('%', :keyword, '%'))
                   or p.phone like concat('%', :keyword, '%'))
              and (:active is null or p.active = :active)
            """)
    Page<Patient> searchPage(
            @Param("keyword") String keyword,
            @Param("active") Boolean active,
            Pageable pageable);
}
