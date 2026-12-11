package com.example.patientservice.messaging;

import com.example.patientservice.config.RabbitMQConfig;
import com.example.patientservice.dto.MedicalRecordCreatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class MedicalRecordEventProducer {

    private static final Logger log = LoggerFactory.getLogger(MedicalRecordEventProducer.class);

    private final RabbitTemplate rabbitTemplate;

    public MedicalRecordEventProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishCreated(MedicalRecordCreatedEvent event) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.APPOINTMENT_EXCHANGE,
                RabbitMQConfig.MEDICAL_RECORD_CREATED_ROUTING_KEY,
                event);
        log.info("Producer - Đã gửi sự kiện medical.record.created appointmentId={}, recordId={}",
                event.appointmentId(), event.recordId());
    }
}
