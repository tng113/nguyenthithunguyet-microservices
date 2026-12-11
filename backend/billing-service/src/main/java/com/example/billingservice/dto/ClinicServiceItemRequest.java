package com.example.billingservice.dto;

import com.example.billingservice.entity.ClinicServiceItem.Category;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ClinicServiceItemRequest(
        @NotBlank(message = "Mã dịch vụ không được để trống")
        @Size(max = 30, message = "Mã dịch vụ tối đa 30 ký tự")
        String code,

        @NotBlank(message = "Tên dịch vụ không được để trống")
        @Size(max = 150, message = "Tên dịch vụ tối đa 150 ký tự")
        String name,

        @NotNull(message = "Cần chọn nhóm dịch vụ")
        Category category,

        @NotNull(message = "Đơn giá không được để trống")
        @PositiveOrZero(message = "Đơn giá không được âm")
        BigDecimal unitPrice,

        @Size(max = 255, message = "Mô tả tối đa 255 ký tự")
        String description,

        Boolean active
) {}
