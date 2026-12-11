package com.example.appointmentservice.controller;

import com.example.appointmentservice.service.AsyncEmailService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/demo")
public class AsyncDemoController {

    private final AsyncEmailService emailService;

    public AsyncDemoController(AsyncEmailService emailService) {
        this.emailService = emailService;
    }

    @PostMapping("/appointment")
    public String simulateAppointment() throws InterruptedException {
        Thread.sleep(1000);
        emailService.sendEmail();
        return "Mô phỏng đặt lịch thành công";
    }
}
