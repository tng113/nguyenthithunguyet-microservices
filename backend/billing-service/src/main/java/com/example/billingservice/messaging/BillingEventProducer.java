package com.example.billingservice.messaging;

import com.example.billingservice.config.RabbitMQConfig;
import com.example.billingservice.dto.ClinicNotificationEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

// [GIAO TIEP BAT DONG BO - RABBITMQ PRODUCER] billing-service -> appointment-service
@Component
public class BillingEventProducer {

    private static final Logger log = LoggerFactory.getLogger(BillingEventProducer.class);

    private final RabbitTemplate rabbitTemplate;

    public BillingEventProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    // [GIAO TIEP BAT DONG BO - RABBITMQ PRODUCER] Gui clinic.notification.invoice-created / invoice-paid qua Exchange wellnest.appointment.events
    public void publishNotification(String routingSuffix, ClinicNotificationEvent event) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.APPOINTMENT_EXCHANGE,
                "clinic.notification." + routingSuffix,
                event);
        log.info("Producer - Đã gửi thông báo clinic.notification.{} refId={}", routingSuffix, event.referenceId());
    }
}
