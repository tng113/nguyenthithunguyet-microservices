package com.example.appointmentservice.repository;

import com.example.appointmentservice.entity.ClinicNotification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClinicNotificationRepository extends JpaRepository<ClinicNotification, Long> {
    List<ClinicNotification> findTop30ByOrderByCreatedAtDesc();
    long countByReadFalse();
}
