package com.example.patientservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record MedicalRecordRequest(
        @NotNull(message = "Cần chọn lịch hẹn")
        @Positive(message = "ID lịch hẹn phải lớn hơn 0")
        Long appointmentId,

        @NotNull(message = "Cần chọn bệnh nhân")
        @Positive(message = "ID bệnh nhân phải lớn hơn 0")
        Long patientId,

        @NotNull(message = "Cần chọn bác sĩ")
        @Positive(message = "ID bác sĩ phải lớn hơn 0")
        Long doctorId,

        @NotBlank(message = "Triệu chứng không được để trống")
        @Size(max = 500, message = "Triệu chứng tối đa 500 ký tự")
        String symptoms,

        @NotBlank(message = "Chẩn đoán không được để trống")
        @Size(max = 500, message = "Chẩn đoán tối đa 500 ký tự")
        String diagnosis,

        @Size(max = 1000, message = "Đơn thuốc tối đa 1000 ký tự")
        String prescription,

        @Size(max = 500, message = "Ghi chú bác sĩ tối đa 500 ký tự")
        String doctorNotes,

        @PositiveOrZero(message = "Phí khám không được âm")
        BigDecimal consultationFee,

        @PositiveOrZero(message = "Tiền thuốc không được âm")
        BigDecimal medicineFee
) {}
