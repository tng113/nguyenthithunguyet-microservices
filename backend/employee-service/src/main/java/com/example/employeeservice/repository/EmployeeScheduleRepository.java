package com.example.employeeservice.repository;

import com.example.employeeservice.entity.EmployeeSchedule;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeScheduleRepository extends JpaRepository<EmployeeSchedule, Long> {
}
