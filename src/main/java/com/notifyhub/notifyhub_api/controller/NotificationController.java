package com.notifyhub.notifyhub_api.controller;

import com.notifyhub.notifyhub_api.dto.NotificationResponse;
import com.notifyhub.notifyhub_api.dto.SnoozeNotificationRequest;
import com.notifyhub.notifyhub_api.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    public List<NotificationResponse> getNotifications() {
        return notificationService.getNotifications();
    }

    @PostMapping("/{id}/acknowledge")
    public NotificationResponse acknowledge(@PathVariable Long id) {
        return notificationService.acknowledge(id);
    }

    @PostMapping("/{id}/snooze")
    public NotificationResponse snooze(
            @PathVariable Long id,
            @RequestBody(required = false) SnoozeNotificationRequest req
    ) {
        return notificationService.snooze(id, req);
    }
}
