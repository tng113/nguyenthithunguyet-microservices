package com.example.employeeservice.repository;

import com.example.employeeservice.entity.EmployeeSchedule;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface EmployeeScheduleRepository extends JpaRepository<EmployeeSchedule, Long> {
    List<EmployeeSchedule> findByEmployee_IdAndWorkDate(Long employeeId, LocalDate workDate);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select schedule from EmployeeSchedule schedule "
            + "where schedule.employee.id = :employeeId and schedule.workDate = :workDate")
    List<EmployeeSchedule> findByEmployeeAndDateForUpdate(
            @Param("employeeId") Long employeeId,
            @Param("workDate") LocalDate workDate);

    @Query("""
            select s from EmployeeSchedule s
            where (:doctorId is null or s.employee.id = :doctorId)
              and (:workDate is null or s.workDate = :workDate)
            order by s.workDate desc, s.startTime asc
            """)
    List<EmployeeSchedule> searchList(
            @Param("doctorId") Long doctorId,
            @Param("workDate") LocalDate workDate);

    @Query("""
            select s from EmployeeSchedule s
            where (:doctorId is null or s.employee.id = :doctorId)
              and (:workDate is null or s.workDate = :workDate)
            """)
    Page<EmployeeSchedule> searchPage(
            @Param("doctorId") Long doctorId,
            @Param("workDate") LocalDate workDate,
            Pageable pageable);

    @Query("""
            select count(s) > 0 from EmployeeSchedule s
            where s.employee.id = :employeeId
              and s.workDate = :workDate
              and (:excludeId is null or s.id <> :excludeId)
              and s.startTime < :endTime
              and s.endTime > :startTime
            """)
    boolean existsOverlappingShift(
            @Param("employeeId") Long employeeId,
            @Param("workDate") LocalDate workDate,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime,
            @Param("excludeId") Long excludeId);
}
