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
        System.out.println("Bắt đầu mô phỏng đặt lịch");
        System.out.println("Request Thread: " + Thread.currentThread().getName());

        Thread.sleep(1000);
        System.out.println("Hoàn tất bước mô phỏng đặt lịch");

        emailService.sendEmail();

        System.out.println("Trả response cho client");
        return "Mô phỏng đặt lịch thành công";
    }
}