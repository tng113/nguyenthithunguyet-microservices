package com.example.employeeservice.repository;

import com.example.employeeservice.entity.EmployeeSchedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface EmployeeScheduleRepository extends JpaRepository<EmployeeSchedule, Long> {
    List<EmployeeSchedule> findByEmployee_IdAndWorkDate(Long employeeId, LocalDate workDate);
}
