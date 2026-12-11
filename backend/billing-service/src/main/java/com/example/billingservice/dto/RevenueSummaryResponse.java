package com.example.billingservice.dto;

import java.math.BigDecimal;

public record RevenueSummaryResponse(
        long totalInvoices,
        long paidInvoices,
        long unpaidInvoices,
        BigDecimal totalPaidRevenue,
        BigDecimal totalUnpaidAmount
) {}
