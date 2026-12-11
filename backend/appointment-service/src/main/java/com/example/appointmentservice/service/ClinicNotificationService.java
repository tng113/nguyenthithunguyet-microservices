package com.example.appointmentservice.service;

import com.example.appointmentservice.entity.ClinicNotification;
import com.example.appointmentservice.repository.ClinicNotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ClinicNotificationService {

    private static final Logger log = LoggerFactory.getLogger(ClinicNotificationService.class);

    private final ClinicNotificationRepository repository;

    public ClinicNotificationService(ClinicNotificationRepository repository) {
        this.repository = repository;
    }

    public List<ClinicNotification> getRecent() {
        return repository.findTop30ByOrderByCreatedAtDesc();
    }

    public long countUnread() {
        return repository.countByReadFalse();
    }

    public ClinicNotification create(String eventType, String title, String message, Long referenceId) {
        ClinicNotification notification = new ClinicNotification();
        notification.setEventType(eventType);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setReferenceId(referenceId);
        ClinicNotification saved = repository.save(notification);
        log.info("Đã lưu thông báo phòng khám type={}, refId={}", eventType, referenceId);
        return saved;
    }

    public ClinicNotification markAsRead(Long id) {
        ClinicNotification notification = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Không tìm thấy thông báo"));
        notification.setRead(true);
        return repository.save(notification);
    }

    public void markAllAsRead() {
        List<ClinicNotification> unread = repository.findTop30ByOrderByCreatedAtDesc()
                .stream()
                .filter(n -> !n.isRead())
                .toList();
        unread.forEach(n -> n.setRead(true));
        if (!unread.isEmpty()) {
            repository.saveAll(unread);
        }
    }
}
