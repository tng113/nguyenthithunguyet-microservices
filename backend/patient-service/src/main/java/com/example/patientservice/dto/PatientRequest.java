package com.example.patientservice.dto;

import com.example.patientservice.entity.Patient.Gender;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record PatientRequest(
        @Size(max = 20, message = "Mã bệnh nhân tối đa 20 ký tự")
        String patientCode,

        @NotBlank(message = "Họ tên bệnh nhân không được để trống")
        @Size(max = 120, message = "Họ tên tối đa 120 ký tự")
        String fullName,

        @NotBlank(message = "Số điện thoại không được để trống")
        @Pattern(regexp = "^[0-9+\\-\\s]{9,20}$", message = "Số điện thoại không hợp lệ (9-20 ký tự số)")
        String phone,

        @Email(message = "Email không hợp lệ")
        @Size(max = 120, message = "Email tối đa 120 ký tự")
        String email,

        @Past(message = "Ngày sinh phải ở quá khứ")
        LocalDate dateOfBirth,

        Gender gender,

        @Size(max = 255, message = "Địa chỉ tối đa 255 ký tự")
        String address,

        @Size(max = 500, message = "Tiền sử bệnh tối đa 500 ký tự")
        String medicalHistory,

        Boolean active
) {}
