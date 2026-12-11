package com.example.appointmentservice.controller;

import com.example.appointmentservice.messaging.EmailProducer;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/demo")
public class RabbitDemoController {

    private final EmailProducer emailProducer;

    public RabbitDemoController(EmailProducer emailProducer) {
        this.emailProducer = emailProducer;
    }

    @PostMapping("/message")
    public String sendMessage() {
        emailProducer.sendMessage("Gửi Email xác nhận đặt lịch");
        return "Đã đưa yêu cầu gửi email vào hàng đợi";
    }
}
