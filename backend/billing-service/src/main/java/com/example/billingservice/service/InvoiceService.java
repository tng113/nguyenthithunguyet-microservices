package com.example.billingservice.service;

import com.example.billingservice.dto.RevenueSummaryResponse;
import com.example.billingservice.entity.Invoice;
import com.example.billingservice.repository.InvoiceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class InvoiceService {

    private static final Logger log = LoggerFactory.getLogger(InvoiceService.class);

    private final InvoiceRepository repository;

    public InvoiceService(InvoiceRepository repository) {
        this.repository = repository;
    }

    public List<Invoice> getAll(Invoice.Status status, Long patientId, Long appointmentId, String keyword) {
        String normalizedKeyword = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
        if (status == null && patientId == null && appointmentId == null && normalizedKeyword == null) {
            return repository.findAll();
        }
        return repository.searchList(status, patientId, appointmentId, normalizedKeyword);
    }

    public Page<Invoice> search(Invoice.Status status, Long patientId, String keyword, Pageable pageable) {
        String normalizedKeyword = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
        return repository.searchPage(status, patientId, normalizedKeyword, pageable);
    }

    public Invoice getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Không tìm thấy hóa đơn"));
    }

    public Invoice getByAppointmentId(Long appointmentId) {
        return repository.findByAppointmentId(appointmentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Chưa có hóa đơn cho lịch hẹn #" + appointmentId));
    }

    public Invoice create(Invoice input) {
        repository.findByAppointmentId(input.getAppointmentId())
                .ifPresent(existing -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Lịch hẹn #" + input.getAppointmentId() + " đã có hóa đơn");
                });

        input.setId(null);
        input.setInvoiceCode("HD-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        input.setStatus(Invoice.Status.UNPAID);
        computeTotal(input);
        Invoice saved = repository.save(input);
        log.info("Lập hóa đơn mới code={}, appointmentId={}, total={}",
                saved.getInvoiceCode(), saved.getAppointmentId(), saved.getTotalAmount());
        return saved;
    }

    public Invoice update(Long id, Invoice input) {
        Invoice existing = getById(id);
        if (existing.getStatus() != Invoice.Status.UNPAID) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Chỉ có thể chỉnh sửa hóa đơn đang chờ thanh toán");
        }
        existing.setConsultationFee(input.getConsultationFee());
        existing.setMedicineFee(input.getMedicineFee());
        existing.setServiceFee(input.getServiceFee());
        existing.setDiscount(input.getDiscount());
        existing.setNote(input.getNote());
        computeTotal(existing);
        return repository.save(existing);
    }

    public Invoice pay(Long id, Invoice.PaymentMethod paymentMethod, String note) {
        Invoice invoice = getById(id);
        if (invoice.getStatus() == Invoice.Status.PAID) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Hóa đơn này đã được thanh toán");
        }
        if (invoice.getStatus() == Invoice.Status.CANCELLED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Không thể thanh toán hóa đơn đã hủy");
        }
        invoice.setPaymentMethod(paymentMethod);
        invoice.setStatus(Invoice.Status.PAID);
        invoice.setPaidAt(LocalDateTime.now());
        if (note != null && !note.isBlank()) {
            invoice.setNote(note.trim());
        }
        Invoice saved = repository.save(invoice);
        log.info("Thanh toán thành công hóa đơn code={}, method={}, amount={}",
                saved.getInvoiceCode(), paymentMethod, saved.getTotalAmount());
        return saved;
    }

    public Invoice cancel(Long id) {
        Invoice invoice = getById(id);
        if (invoice.getStatus() == Invoice.Status.PAID) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Không thể hủy hóa đơn đã thanh toán");
        }
        invoice.setStatus(Invoice.Status.CANCELLED);
        return repository.save(invoice);
    }

    public void delete(Long id) {
        Invoice invoice = getById(id);
        if (invoice.getStatus() == Invoice.Status.PAID) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Không được xóa hóa đơn đã thanh toán");
        }
        repository.delete(invoice);
        log.info("Đã xóa hóa đơn id={}", id);
    }

    public RevenueSummaryResponse getSummary() {
        long total = repository.count();
        long paid = repository.countByStatus(Invoice.Status.PAID);
        long unpaid = repository.countByStatus(Invoice.Status.UNPAID);
        BigDecimal paidRevenue = repository.sumTotalByStatus(Invoice.Status.PAID);
        BigDecimal unpaidAmount = repository.sumTotalByStatus(Invoice.Status.UNPAID);
        return new RevenueSummaryResponse(total, paid, unpaid, paidRevenue, unpaidAmount);
    }

    protected void computeTotal(Invoice invoice) {
        BigDecimal consultation = defaultZero(invoice.getConsultationFee());
        BigDecimal medicine = defaultZero(invoice.getMedicineFee());
        BigDecimal service = defaultZero(invoice.getServiceFee());
        BigDecimal discount = defaultZero(invoice.getDiscount());

        BigDecimal gross = consultation.add(medicine).add(service);
        if (discount.compareTo(gross) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Số tiền giảm giá không được vượt quá tổng chi phí");
        }
        invoice.setConsultationFee(consultation);
        invoice.setMedicineFee(medicine);
        invoice.setServiceFee(service);
        invoice.setDiscount(discount);
        invoice.setTotalAmount(gross.subtract(discount));
    }

    private BigDecimal defaultZero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
