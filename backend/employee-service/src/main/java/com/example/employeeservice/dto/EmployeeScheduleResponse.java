package com.example.employeeservice.dto;

import com.example.employeeservice.entity.EmployeeSchedule;

import java.time.LocalDate;
import java.time.LocalTime;

public record EmployeeScheduleResponse(
        Long id,
        EmployeeResponse employee,
        LocalDate workDate,
        LocalTime startTime,
        LocalTime endTime,
        Integer maxPatients
) {
    public static EmployeeScheduleResponse from(EmployeeSchedule schedule) {
        return new EmployeeScheduleResponse(
                schedule.getId(),
                EmployeeResponse.from(schedule.getEmployee()),
                schedule.getWorkDate(),
                schedule.getStartTime(),
                schedule.getEndTime(),
                schedule.getMaxPatients()
        );
    }
}