package com.example.appointmentservice.scheduler;

import com.example.appointmentservice.dto.ClinicNotificationEvent;
import com.example.appointmentservice.entity.Appointment;
import com.example.appointmentservice.messaging.AppointmentEventProducer;
import com.example.appointmentservice.repository.AppointmentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class AppointmentReminderScheduler {

    private static final Logger log = LoggerFactory.getLogger(AppointmentReminderScheduler.class);

    private final AppointmentRepository repository;
    private final AppointmentEventProducer eventProducer;

    public AppointmentReminderScheduler(AppointmentRepository repository,
                                        AppointmentEventProducer eventProducer) {
        this.repository = repository;
        this.eventProducer = eventProducer;
    }

    @Scheduled(fixedDelayString = "${app.scheduler.appointment-reminder-ms:3600000}", initialDelay = 15000)
    public void sendUpcomingAppointmentReminders() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime next24h = now.plusHours(24);
        List<Appointment> upcoming = repository.findByStatusAndAppointmentAtBetween(
                Appointment.Status.CONFIRMED, now, next24h);

        if (upcoming.isEmpty()) {
            log.debug("Scheduler: Không có lịch hẹn CONFIRMED trong 24 giờ tới");
            return;
        }

        try {
            eventProducer.publishNotification("reminder", new ClinicNotificationEvent(
                    "REMINDER",
                    "Nhắc lịch khám sắp tới",
                    "Hiện có " + upcoming.size() + " lịch hẹn đã xác nhận trong 24 giờ tới.",
                    upcoming.get(0).getId()));
            log.info("Scheduler: Đã gửi thông báo nhắc {} lịch hẹn sắp tới", upcoming.size());
        } catch (Exception exception) {
            log.warn("Scheduler: Chưa gửi được nhắc lịch qua RabbitMQ ({})", exception.getMessage());
        }
    }
}
