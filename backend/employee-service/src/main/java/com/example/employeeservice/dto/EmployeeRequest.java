package com.example.employeeservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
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

        @Pattern(regexp = "^$|^[0-9+\\-\\s]{9,20}$", message = "Số điện thoại không hợp lệ")
        @Size(max = 20, message = "Số điện thoại tối đa 20 ký tự")
        String phone,

        @Email(message = "Email không hợp lệ")
        @Size(max = 120, message = "Email tối đa 120 ký tự")
        String email,

        Boolean active
) {}
