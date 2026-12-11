package com.example.appointmentservice.messaging;

import com.example.appointmentservice.config.RabbitMQConfig;
import com.example.appointmentservice.dto.AppointmentBookedEvent;
import com.example.appointmentservice.dto.AppointmentCancelledEvent;
import com.example.appointmentservice.dto.ClinicNotificationEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

// [GIAO TIEP BAT DONG BO - RABBITMQ PRODUCER] appointment-service gui su kien qua Exchange wellnest.appointment.events
@Component
public class AppointmentEventProducer {

    private static final Logger log = LoggerFactory.getLogger(AppointmentEventProducer.class);

    private final RabbitTemplate rabbitTemplate;

    public AppointmentEventProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    // [GIAO TIEP BAT DONG BO - RABBITMQ PRODUCER] Gui appointment.created -> employee-service (giu cho ca truc)
    public void publish(AppointmentBookedEvent event) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.APPOINTMENT_EXCHANGE,
                RabbitMQConfig.APPOINTMENT_CREATED_ROUTING_KEY,
                event);
        log.info("Producer - Gửi sự kiện appointment.created appointmentId={}", event.appointmentId());
    }

    // [GIAO TIEP BAT DONG BO - RABBITMQ PRODUCER] Gui appointment.cancelled -> employee-service (giai phong cho ca truc)
    public void publishCancelled(AppointmentCancelledEvent event) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.APPOINTMENT_EXCHANGE,
                RabbitMQConfig.APPOINTMENT_CANCELLED_ROUTING_KEY,
                event);
        log.info("Producer - Gửi sự kiện appointment.cancelled appointmentId={}", event.appointmentId());
    }

    // [GIAO TIEP BAT DONG BO - RABBITMQ PRODUCER] Gui clinic.notification.<suffix> -> appointment-service (luu thong bao)
    public void publishNotification(String routingSuffix, ClinicNotificationEvent event) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.APPOINTMENT_EXCHANGE,
                "clinic.notification." + routingSuffix,
                event);
        log.info("Producer - Gửi thông báo clinic.notification.{} refId={}", routingSuffix, event.referenceId());
    }
}
