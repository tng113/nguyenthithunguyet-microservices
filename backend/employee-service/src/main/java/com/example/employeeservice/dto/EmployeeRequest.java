package com.example.employeeservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EmployeeRequest(
        @NotBlank(message = "Họ tên không được để trống")
        @Size(max = 120, message = "Họ tên tối đa 120 ký tự")
        String fullName,

        @NotBlank(message = "Vai trò không được để trống")
        @Size(max = 30, message = "Vai trò tối đa 30 ký tự")
        String role,

        @Size(max = 100, message = "Chuyên khoa tối đa 100 ký tự")
        String specialty,

        Boolean active
) {}