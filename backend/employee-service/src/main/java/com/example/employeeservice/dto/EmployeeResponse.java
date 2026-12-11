package com.example.employeeservice.dto;

import com.example.employeeservice.entity.Employee;

public record EmployeeResponse(
        Long id,
        String fullName,
        String role,
        String specialty,
        String phone,
        String email,
        boolean active
) {
    public static EmployeeResponse from(Employee employee) {
        return new EmployeeResponse(
                employee.getId(),
                employee.getFullName(),
                employee.getRole(),
                employee.getSpecialty(),
                employee.getPhone(),
                employee.getEmail(),
                employee.isActive()
        );
    }
}
