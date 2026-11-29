package com.example.employeeservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;
import java.time.LocalTime;

public record EmployeeScheduleRequest(
        @NotNull(message = "Cần chọn bác sĩ")
        @Valid EmployeeRef employee,

        @NotNull(message = "Cần nhập ngày trực")
        LocalDate workDate,

        @NotNull(message = "Cần nhập giờ bắt đầu")
        LocalTime startTime,

        @NotNull(message = "Cần nhập giờ kết thúc")
        LocalTime endTime,

        @NotNull(message = "Cần nhập số bệnh nhân tối đa")
        @Positive(message = "Số bệnh nhân tối đa phải lớn hơn 0")
        Integer maxPatients
) {
    public record EmployeeRef(
            @NotNull(message = "Cần nhập ID bác sĩ")
            @Positive(message = "ID bác sĩ phải lớn hơn 0")
            Long id
    ) {}
}