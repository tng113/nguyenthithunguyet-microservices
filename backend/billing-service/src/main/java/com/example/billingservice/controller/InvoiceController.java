package com.example.billingservice.controller;

import com.example.billingservice.dto.*;
import com.example.billingservice.entity.Invoice;
import com.example.billingservice.service.InvoiceService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {

    private final InvoiceService service;

    public InvoiceController(InvoiceService service) {
        this.service = service;
    }

    @GetMapping
    public List<InvoiceResponse> getAll(
            @RequestParam(required = false) Invoice.Status status,
            @RequestParam(required = false) Long patientId,
            @RequestParam(required = false) Long appointmentId,
            @RequestParam(required = false) String keyword) {
        return service.getAll(status, patientId, appointmentId, keyword).stream()
                .map(InvoiceResponse::from)
                .toList();
    }

    @GetMapping("/search")
    public PageResponse<InvoiceResponse> search(
            @RequestParam(required = false) Invoice.Status status,
            @RequestParam(required = false) Long patientId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<InvoiceResponse> result = service.search(
                        status,
                        patientId,
                        keyword,
                        PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100),
                                Sort.by(Sort.Direction.DESC, "createdAt")))
                .map(InvoiceResponse::from);
        return PageResponse.from(result);
    }

    @GetMapping("/summary")
    public RevenueSummaryResponse getSummary() {
        return service.getSummary();
    }

    @GetMapping("/{id}")
    public InvoiceResponse getById(@PathVariable Long id) {
        return InvoiceResponse.from(service.getById(id));
    }

    @GetMapping("/appointment/{appointmentId}")
    public InvoiceResponse getByAppointmentId(@PathVariable Long appointmentId) {
        return InvoiceResponse.from(service.getByAppointmentId(appointmentId));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InvoiceResponse create(@Valid @RequestBody InvoiceRequest request) {
        return InvoiceResponse.from(service.create(toEntity(request)));
    }

    @PutMapping("/{id}")
    public InvoiceResponse update(
            @PathVariable Long id,
            @Valid @RequestBody InvoiceRequest request) {
        return InvoiceResponse.from(service.update(id, toEntity(request)));
    }

    @PostMapping("/{id}/pay")
    public InvoiceResponse pay(
            @PathVariable Long id,
            @Valid @RequestBody InvoicePayRequest request) {
        return InvoiceResponse.from(service.pay(id, request.paymentMethod(), request.note()));
    }

    @PatchMapping("/{id}/cancel")
    public InvoiceResponse cancel(@PathVariable Long id) {
        return InvoiceResponse.from(service.cancel(id));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    private Invoice toEntity(InvoiceRequest request) {
        Invoice invoice = new Invoice();
        invoice.setAppointmentId(request.appointmentId());
        invoice.setPatientId(request.patientId());
        invoice.setDoctorId(request.doctorId());
        invoice.setConsultationFee(request.consultationFee() != null ? request.consultationFee() : new BigDecimal("200000.00"));
        invoice.setMedicineFee(request.medicineFee() != null ? request.medicineFee() : BigDecimal.ZERO);
        invoice.setServiceFee(request.serviceFee() != null ? request.serviceFee() : BigDecimal.ZERO);
        invoice.setDiscount(request.discount() != null ? request.discount() : BigDecimal.ZERO);
        invoice.setNote(request.note() != null ? request.note().trim() : null);
        return invoice;
    }
}
