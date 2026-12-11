package com.example.billingservice.messaging;

import com.example.billingservice.config.RabbitMQConfig;
import com.example.billingservice.dto.MedicalRecordCreatedEvent;
import com.example.billingservice.service.InvoiceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

/**
 * Consumer: nhận sự kiện "đã tạo hồ sơ khám" từ Patient Service và tự động lập hóa đơn.
 * Chống xử lý trùng lặp (idempotent): mỗi lịch hẹn chỉ có 1 hóa đơn
 * (kiểm tra appointmentId trước khi tạo + ràng buộc UNIQUE uk_invoice_appointment trong DB).
 */
// [GIAO TIEP BAT DONG BO - RABBITMQ CONSUMER] billing-service nhan su kien ho so kham tu patient-service
@Component
public class MedicalRecordEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(MedicalRecordEventConsumer.class);

    private final InvoiceService invoiceService;

    public MedicalRecordEventConsumer(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    // [GIAO TIEP BAT DONG BO - RABBITMQ CONSUMER] Queue medical.record.created.billing.queue (tu patient-service -> tu dong lap hoa don, chong trung lap theo appointmentId)
    @RabbitListener(queues = RabbitMQConfig.MEDICAL_RECORD_CREATED_BILLING_QUEUE)
    public void handle(MedicalRecordCreatedEvent event) {
        log.info("Consumer - Nhận medical.record.created recordId={}, appointmentId={}",
                event == null ? null : event.recordId(), event == null ? null : event.appointmentId());

        if (event == null || event.appointmentId() == null || event.patientId() == null || event.doctorId() == null) {
            // Message không hợp lệ -> không requeue, chuyển sang dead-letter queue
            throw new AmqpRejectAndDontRequeueException("Message hồ sơ khám không hợp lệ");
        }

        try {
            invoiceService.createFromMedicalRecord(event);
        } catch (DataIntegrityViolationException ex) {
            log.warn("Bỏ qua message trùng (ràng buộc UNIQUE) cho lịch hẹn #{}", event.appointmentId());
        } catch (org.springframework.web.server.ResponseStatusException ex) {
            log.warn("Không lập được hóa đơn cho lịch hẹn #{}: {}", event.appointmentId(), ex.getReason());
        }
    }
}
