package com.example.appointmentservice.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    public void sendEmail() throws InterruptedException {
        log.info("Bắt đầu mô phỏng gửi email trên thread={}", Thread.currentThread().getName());
        Thread.sleep(5000);
        log.info("Hoàn tất mô phỏng gửi email");
    }
}
