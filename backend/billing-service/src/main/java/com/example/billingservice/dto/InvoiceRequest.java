package com.example.billingservice.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record InvoiceRequest(
        @NotNull(message = "Cần chọn lịch hẹn")
        @Positive(message = "ID lịch hẹn phải lớn hơn 0")
        Long appointmentId,

        @NotNull(message = "Cần chọn bệnh nhân")
        @Positive(message = "ID bệnh nhân phải lớn hơn 0")
        Long patientId,

        @NotNull(message = "Cần chọn bác sĩ")
        @Positive(message = "ID bác sĩ phải lớn hơn 0")
        Long doctorId,

        @PositiveOrZero(message = "Phí khám không được âm")
        BigDecimal consultationFee,

        @PositiveOrZero(message = "Tiền thuốc không được âm")
        BigDecimal medicineFee,

        @PositiveOrZero(message = "Phí dịch vụ không được âm")
        BigDecimal serviceFee,

        @PositiveOrZero(message = "Giảm giá không được âm")
        BigDecimal discount,

        @Size(max = 255, message = "Ghi chú tối đa 255 ký tự")
        String note
) {}
