package com.example.employeeservice.messaging;

import com.example.employeeservice.config.RabbitMQConfig;
import com.example.employeeservice.dto.AppointmentBookedEvent;
import com.example.employeeservice.dto.AppointmentCancelledEvent;
import com.example.employeeservice.entity.AppointmentReservation;
import com.example.employeeservice.service.AppointmentReservationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class AppointmentEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(AppointmentEventConsumer.class);

    private final AppointmentReservationService reservationService;

    public AppointmentEventConsumer(AppointmentReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @RabbitListener(queues = RabbitMQConfig.APPOINTMENT_CREATED_QUEUE)
    public void receive(AppointmentBookedEvent event) {
        log.info("Consumer - Nhận appointment.created event appointmentId={}", event.appointmentId());
        AppointmentReservation reservation = reservationService.reserve(event);
        log.info("Consumer - Kết quả giữ chỗ: status={}, appointmentId={}",
                reservation.getStatus(), reservation.getAppointmentId());
    }

    @RabbitListener(queues = RabbitMQConfig.APPOINTMENT_CANCELLED_QUEUE)
    public void receiveCancelled(AppointmentCancelledEvent event) {
        log.info("Consumer - Nhận appointment.cancelled event appointmentId={}", event.appointmentId());
        reservationService.cancelReservation(event);
    }
}
