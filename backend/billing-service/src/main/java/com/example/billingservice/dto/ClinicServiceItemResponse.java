package com.example.billingservice.dto;

import com.example.billingservice.entity.ClinicServiceItem;

import java.math.BigDecimal;

public record ClinicServiceItemResponse(
        Long id,
        String code,
        String name,
        ClinicServiceItem.Category category,
        BigDecimal unitPrice,
        String description,
        boolean active
) {
    public static ClinicServiceItemResponse from(ClinicServiceItem item) {
        return new ClinicServiceItemResponse(
                item.getId(),
                item.getCode(),
                item.getName(),
                item.getCategory(),
                item.getUnitPrice(),
                item.getDescription(),
                item.isActive()
        );
    }
}
