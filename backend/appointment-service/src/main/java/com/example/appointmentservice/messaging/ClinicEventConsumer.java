package com.example.appointmentservice.messaging;

import com.example.appointmentservice.config.RabbitMQConfig;
import com.example.appointmentservice.dto.ClinicNotificationEvent;
import com.example.appointmentservice.dto.MedicalRecordCreatedEvent;
import com.example.appointmentservice.entity.Appointment;
import com.example.appointmentservice.repository.AppointmentRepository;
import com.example.appointmentservice.service.ClinicNotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

// [GIAO TIEP BAT DONG BO - RABBITMQ CONSUMER] appointment-service nhan su kien tu patient-service va billing-service
@Component
public class ClinicEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(ClinicEventConsumer.class);

    private final AppointmentRepository appointmentRepository;
    private final ClinicNotificationService notificationService;

    public ClinicEventConsumer(AppointmentRepository appointmentRepository,
                               ClinicNotificationService notificationService) {
        this.appointmentRepository = appointmentRepository;
        this.notificationService = notificationService;
    }

    // [GIAO TIEP BAT DONG BO - RABBITMQ CONSUMER] Queue medical.record.created.appointment.queue (tu patient-service -> cap nhat COMPLETED, chong trung lap)
    @RabbitListener(queues = RabbitMQConfig.MEDICAL_RECORD_CREATED_APPOINTMENT_QUEUE)
    public void onMedicalRecordCreated(MedicalRecordCreatedEvent event) {
        log.info("Consumer - Nhận medical.record.created appointmentId={}", event.appointmentId());
        appointmentRepository.findById(event.appointmentId()).ifPresent(appointment -> {
            if (appointment.getStatus() == Appointment.Status.COMPLETED) {
                log.info("Lịch hẹn #{} đã ở trạng thái COMPLETED, bỏ qua cập nhật trùng lặp", appointment.getId());
                return;
            }
            appointment.setStatus(Appointment.Status.COMPLETED);
            appointmentRepository.save(appointment);
            notificationService.create(
                    "MEDICAL_RECORD_CREATED",
                    "Hoàn tất khám bệnh",
                    "Lịch hẹn #" + appointment.getId() + " đã hoàn tất khám với chẩn đoán: " + event.diagnosis(),
                    appointment.getId());
        });
    }

    // [GIAO TIEP BAT DONG BO - RABBITMQ CONSUMER] Queue clinic.notification.queue (tu appointment-service & billing-service -> luu thong bao)
    @RabbitListener(queues = RabbitMQConfig.CLINIC_NOTIFICATION_QUEUE)
    public void onNotification(ClinicNotificationEvent event) {
        log.info("Consumer - Nhận thông báo type={}, refId={}", event.eventType(), event.referenceId());
        notificationService.create(
                event.eventType(),
                event.title(),
                event.message(),
                event.referenceId());
    }
}
