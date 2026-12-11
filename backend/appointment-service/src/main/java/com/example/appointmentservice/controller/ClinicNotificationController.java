package com.example.appointmentservice.controller;

import com.example.appointmentservice.dto.ClinicNotificationResponse;
import com.example.appointmentservice.service.ClinicNotificationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class ClinicNotificationController {

    private final ClinicNotificationService service;

    public ClinicNotificationController(ClinicNotificationService service) {
        this.service = service;
    }

    @GetMapping
    public List<ClinicNotificationResponse> getRecent() {
        return service.getRecent().stream()
                .map(ClinicNotificationResponse::from)
                .toList();
    }

    @GetMapping("/unread-count")
    public Map<String, Long> getUnreadCount() {
        return Map.of("unreadCount", service.countUnread());
    }

    @PatchMapping("/{id}/read")
    public ClinicNotificationResponse markRead(@PathVariable Long id) {
        return ClinicNotificationResponse.from(service.markAsRead(id));
    }

    @PatchMapping("/read-all")
    public Map<String, String> markAllRead() {
        service.markAllAsRead();
        return Map.of("message", "Đã đánh dấu tất cả thông báo là đã đọc");
    }
}
