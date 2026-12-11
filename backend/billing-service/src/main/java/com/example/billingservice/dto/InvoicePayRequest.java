package com.example.billingservice.dto;

import com.example.billingservice.entity.Invoice;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record InvoicePayRequest(
        @NotNull(message = "Cần chọn phương thức thanh toán")
        Invoice.PaymentMethod paymentMethod,

        @Size(max = 255, message = "Ghi chú tối đa 255 ký tự")
        String note
) {}
