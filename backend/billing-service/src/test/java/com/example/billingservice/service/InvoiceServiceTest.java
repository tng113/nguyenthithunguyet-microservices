package com.example.billingservice.service;

import com.example.billingservice.client.AppointmentClient;
import com.example.billingservice.client.PatientClient;
import com.example.billingservice.dto.AppointmentSummaryResponse;
import com.example.billingservice.dto.ClinicNotificationEvent;
import com.example.billingservice.dto.MedicalRecordCreatedEvent;
import com.example.billingservice.dto.PatientSummaryResponse;
import com.example.billingservice.entity.Invoice;
import com.example.billingservice.messaging.BillingEventProducer;
import com.example.billingservice.repository.InvoiceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class InvoiceServiceTest {

    private InvoiceRepository repository;
    private AppointmentClient appointmentClient;
    private PatientClient patientClient;
    private BillingEventProducer producer;
    private InvoiceService service;

    @BeforeEach
    void setUp() {
        repository = mock(InvoiceRepository.class);
        appointmentClient = mock(AppointmentClient.class);
        patientClient = mock(PatientClient.class);
        producer = mock(BillingEventProducer.class);
        service = new InvoiceService(repository, appointmentClient, patientClient, producer);
    }

    @Test
    void createValidatesUpstreamComputesTotalAndPublishesNotification() {
        when(repository.findByAppointmentId(10L)).thenReturn(Optional.empty());
        when(appointmentClient.getById(10L)).thenReturn(new AppointmentSummaryResponse(
                10L, 1L, 2L, LocalDateTime.now().plusDays(1), "COMPLETED"));
        when(patientClient.getById(1L)).thenReturn(new PatientSummaryResponse(
                1L, "BN001", "Nguyễn Văn An", "0901234567", true));
        when(repository.save(any(Invoice.class))).thenAnswer(inv -> {
            Invoice i = inv.getArgument(0);
            i.setId(50L);
            return i;
        });

        Invoice input = new Invoice();
        input.setAppointmentId(10L);
        input.setPatientId(1L);
        input.setConsultationFee(new BigDecimal("200000"));
        input.setMedicineFee(new BigDecimal("50000"));
        input.setServiceFee(new BigDecimal("30000"));
        input.setDiscount(new BigDecimal("10000"));

        Invoice saved = service.create(input);

        assertEquals(50L, saved.getId());
        assertEquals(2L, saved.getDoctorId());
        assertEquals(Invoice.Status.UNPAID, saved.getStatus());
        assertEquals(new BigDecimal("270000"), saved.getTotalAmount());
        verify(producer).publishNotification(eq("invoice-created"), any(ClinicNotificationEvent.class));
    }

    @Test
    void createRejectsCancelledAppointment() {
        when(repository.findByAppointmentId(10L)).thenReturn(Optional.empty());
        when(appointmentClient.getById(10L)).thenReturn(new AppointmentSummaryResponse(
                10L, 1L, 2L, LocalDateTime.now().plusDays(1), "CANCELLED"));

        Invoice input = buildValidInput(10L, 1L, 2L);
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.create(input));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verify(repository, never()).save(any());
    }

    @Test
    void createRejectsMismatchedPatient() {
        when(repository.findByAppointmentId(10L)).thenReturn(Optional.empty());
        when(appointmentClient.getById(10L)).thenReturn(new AppointmentSummaryResponse(
                10L, 99L, 2L, LocalDateTime.now().plusDays(1), "CONFIRMED"));

        Invoice input = buildValidInput(10L, 1L, 2L);
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.create(input));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verify(repository, never()).save(any());
    }

    @Test
    void createRejectsInactivePatient() {
        when(repository.findByAppointmentId(10L)).thenReturn(Optional.empty());
        when(appointmentClient.getById(10L)).thenReturn(new AppointmentSummaryResponse(
                10L, 1L, 2L, LocalDateTime.now().plusDays(1), "CONFIRMED"));
        when(patientClient.getById(1L)).thenReturn(new PatientSummaryResponse(
                1L, "BN001", "Nguyễn Văn An", "0901234567", false));

        Invoice input = buildValidInput(10L, 1L, 2L);
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.create(input));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verify(repository, never()).save(any());
    }

    @Test
    void createRejectsDuplicateAppointmentId() {
        when(repository.findByAppointmentId(10L)).thenReturn(Optional.of(new Invoice()));

        Invoice input = buildValidInput(10L, 1L, 2L);
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.create(input));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }

    @Test
    void createRejectsDiscountExceedingGross() {
        when(repository.findByAppointmentId(10L)).thenReturn(Optional.empty());
        when(appointmentClient.getById(10L)).thenReturn(new AppointmentSummaryResponse(
                10L, 1L, 2L, LocalDateTime.now().plusDays(1), "CONFIRMED"));
        when(patientClient.getById(1L)).thenReturn(new PatientSummaryResponse(
                1L, "BN001", "Nguyễn Văn An", "0901234567", true));

        Invoice input = buildValidInput(10L, 1L, 2L);
        input.setConsultationFee(new BigDecimal("100000"));
        input.setDiscount(new BigDecimal("150000"));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.create(input));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    void payUpdatesStatusAndPublishesInvoicePaidNotification() {
        Invoice invoice = new Invoice();
        invoice.setId(5L);
        invoice.setInvoiceCode("HD-ABC123");
        invoice.setStatus(Invoice.Status.UNPAID);
        invoice.setTotalAmount(new BigDecimal("250000"));

        when(repository.findById(5L)).thenReturn(Optional.of(invoice));
        when(repository.save(any(Invoice.class))).thenAnswer(inv -> inv.getArgument(0));

        Invoice paid = service.pay(5L, Invoice.PaymentMethod.CASH, "Đã thu đủ");

        assertEquals(Invoice.Status.PAID, paid.getStatus());
        assertEquals(Invoice.PaymentMethod.CASH, paid.getPaymentMethod());
        assertNotNull(paid.getPaidAt());
        verify(producer).publishNotification(eq("invoice-paid"), any(ClinicNotificationEvent.class));
    }

    @Test
    void createFromMedicalRecordIsIdempotentForDuplicateAppointment() {
        Invoice existing = new Invoice();
        existing.setId(77L);
        existing.setAppointmentId(10L);
        existing.setInvoiceCode("HD-EXIST");

        when(repository.findByAppointmentId(10L)).thenReturn(Optional.of(existing));

        MedicalRecordCreatedEvent event = new MedicalRecordCreatedEvent(
                3L, 10L, 1L, 2L, new BigDecimal("200000"), new BigDecimal("50000"), "Cảm", LocalDateTime.now());

        Invoice result = service.createFromMedicalRecord(event);

        assertEquals(77L, result.getId());
        verify(repository, never()).save(any());
        verify(producer, never()).publishNotification(any(), any());
    }

    private Invoice buildValidInput(Long appointmentId, Long patientId, Long doctorId) {
        Invoice invoice = new Invoice();
        invoice.setAppointmentId(appointmentId);
        invoice.setPatientId(patientId);
        invoice.setDoctorId(doctorId);
        invoice.setConsultationFee(new BigDecimal("200000"));
        return invoice;
    }
}
