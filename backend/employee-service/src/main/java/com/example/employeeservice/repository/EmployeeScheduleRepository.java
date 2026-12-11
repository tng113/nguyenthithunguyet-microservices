package com.example.employeeservice.repository;

import com.example.employeeservice.entity.EmployeeSchedule;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface EmployeeScheduleRepository extends JpaRepository<EmployeeSchedule, Long> {
    List<EmployeeSchedule> findByEmployee_IdAndWorkDate(Long employeeId, LocalDate workDate);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select schedule from EmployeeSchedule schedule "
            + "where schedule.employee.id = :employeeId and schedule.workDate = :workDate")
    List<EmployeeSchedule> findByEmployeeAndDateForUpdate(
            @Param("employeeId") Long employeeId,
            @Param("workDate") LocalDate workDate);
}
