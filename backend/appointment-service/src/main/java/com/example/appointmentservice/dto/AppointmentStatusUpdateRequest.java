package com.example.appointmentservice.dto;

import com.example.appointmentservice.entity.Appointment;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AppointmentStatusUpdateRequest(
        @NotNull(message = "Cần chọn trạng thái mới")
        Appointment.Status status,

        @Size(max = 255, message = "Ghi chú tối đa 255 ký tự")
        String notes
) {}
