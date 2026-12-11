package com.example.billingservice.messaging;

import com.example.billingservice.dto.MedicalRecordCreatedEvent;
import com.example.billingservice.entity.Invoice;
import com.example.billingservice.service.InvoiceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class MedicalRecordEventConsumerTest {

    private InvoiceService invoiceService;
    private MedicalRecordEventConsumer consumer;

    @BeforeEach
    void setUp() {
        invoiceService = mock(InvoiceService.class);
        consumer = new MedicalRecordEventConsumer(invoiceService);
    }

    @Test
    void rejectsInvalidEventWithoutRequeue() {
        assertThrows(AmqpRejectAndDontRequeueException.class, () -> consumer.handle(null));

        MedicalRecordCreatedEvent missingIds = new MedicalRecordCreatedEvent(
                1L, null, 1L, 2L, BigDecimal.TEN, BigDecimal.ZERO, "Cảm", LocalDateTime.now());
        assertThrows(AmqpRejectAndDontRequeueException.class, () -> consumer.handle(missingIds));
        verifyNoInteractions(invoiceService);
    }

    @Test
    void delegatesValidEventToInvoiceService() {
        MedicalRecordCreatedEvent event = new MedicalRecordCreatedEvent(
                5L, 10L, 1L, 2L, new BigDecimal("200000"), new BigDecimal("85000"), "Viêm họng", LocalDateTime.now());
        when(invoiceService.createFromMedicalRecord(event)).thenReturn(new Invoice());

        assertDoesNotThrow(() -> consumer.handle(event));
        verify(invoiceService).createFromMedicalRecord(event);
    }

    @Test
    void ignoresDuplicateDataIntegrityViolationIdempotently() {
        MedicalRecordCreatedEvent event = new MedicalRecordCreatedEvent(
                5L, 10L, 1L, 2L, new BigDecimal("200000"), new BigDecimal("85000"), "Viêm họng", LocalDateTime.now());
        when(invoiceService.createFromMedicalRecord(event))
                .thenThrow(new DataIntegrityViolationException("uk_invoice_appointment"));

        assertDoesNotThrow(() -> consumer.handle(event));
    }
}
