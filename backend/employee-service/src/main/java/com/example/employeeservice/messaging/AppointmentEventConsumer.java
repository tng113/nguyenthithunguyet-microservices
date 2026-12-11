package com.example.employeeservice.messaging;

import com.example.employeeservice.config.RabbitMQConfig;
import com.example.employeeservice.dto.AppointmentBookedEvent;
import com.example.employeeservice.entity.AppointmentReservation;
import com.example.employeeservice.service.AppointmentReservationService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class AppointmentEventConsumer {

    private final AppointmentReservationService reservationService;

    public AppointmentEventConsumer(AppointmentReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @RabbitListener(queues = RabbitMQConfig.APPOINTMENT_CREATED_QUEUE)
    public void receive(AppointmentBookedEvent event) {
        System.out.println("Consumer - Nhận appointment event: " + event.appointmentId());
        System.out.println("Consumer Thread: " + Thread.currentThread().getName());

        AppointmentReservation reservation = reservationService.reserve(event);
        System.out.println("Consumer - Trạng thái giữ chỗ: " + reservation.getStatus()
                + ", appointmentId=" + reservation.getAppointmentId());
    }
}
