package com.example.appointmentservice.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record AppointmentRequest(
        @NotNull(message = "Cần nhập ID bệnh nhân")
        @Positive(message = "ID bệnh nhân phải lớn hơn 0")
        Long patientId,

        @NotNull(message = "Cần chọn bác sĩ")
        @Positive(message = "ID bác sĩ phải lớn hơn 0")
        Long doctorId,

        @NotNull(message = "Cần chọn thời gian khám")
        @Future(message = "Thời gian khám phải ở tương lai")
        LocalDateTime appointmentAt,

        @Size(max = 255, message = "Lý do khám tối đa 255 ký tự")
        String reason
) {}