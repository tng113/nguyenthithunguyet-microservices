package com.example.billingservice.dto;

import com.example.billingservice.entity.Invoice;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record InvoiceResponse(
        Long id,
        String invoiceCode,
        Long appointmentId,
        Long patientId,
        Long doctorId,
        BigDecimal consultationFee,
        BigDecimal medicineFee,
        BigDecimal serviceFee,
        BigDecimal discount,
        BigDecimal totalAmount,
        Invoice.PaymentMethod paymentMethod,
        Invoice.Status status,
        String note,
        LocalDateTime createdAt,
        LocalDateTime paidAt
) {
    public static InvoiceResponse from(Invoice invoice) {
        return new InvoiceResponse(
                invoice.getId(),
                invoice.getInvoiceCode(),
                invoice.getAppointmentId(),
                invoice.getPatientId(),
                invoice.getDoctorId(),
                invoice.getConsultationFee(),
                invoice.getMedicineFee(),
                invoice.getServiceFee(),
                invoice.getDiscount(),
                invoice.getTotalAmount(),
                invoice.getPaymentMethod(),
                invoice.getStatus(),
                invoice.getNote(),
                invoice.getCreatedAt(),
                invoice.getPaidAt()
        );
    }
}
