package com.example.appointmentservice.messaging;

import com.example.appointmentservice.config.RabbitMQConfig;
import com.example.appointmentservice.service.EmailService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class EmailConsumer {

    private final EmailService emailService;

    public EmailConsumer(EmailService emailService) {
        this.emailService = emailService;
    }

    @RabbitListener(queues = RabbitMQConfig.EMAIL_QUEUE)
    public void receiveMessage(String message) throws InterruptedException {
        System.out.println("Consumer - Nhận Message: " + message);
        System.out.println("Consumer Thread: " + Thread.currentThread().getName());
        emailService.sendEmail();
    }
}
