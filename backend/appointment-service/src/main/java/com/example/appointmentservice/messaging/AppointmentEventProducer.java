package com.example.appointmentservice.messaging;

import com.example.appointmentservice.config.RabbitMQConfig;
import com.example.appointmentservice.dto.AppointmentBookedEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class AppointmentEventProducer {

    private final RabbitTemplate rabbitTemplate;

    public AppointmentEventProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publish(AppointmentBookedEvent event) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.APPOINTMENT_EXCHANGE,
                RabbitMQConfig.APPOINTMENT_CREATED_ROUTING_KEY,
                event);
        System.out.println("Producer - Đã gửi appointment event: " + event.appointmentId());
    }
}
