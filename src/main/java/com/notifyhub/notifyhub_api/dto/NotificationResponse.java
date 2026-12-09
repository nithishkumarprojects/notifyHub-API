package com.notifyhub.notifyhub_api.dto;

import com.notifyhub.notifyhub_api.entity.Notification;
import com.notifyhub.notifyhub_api.entity.Reminder;
import com.notifyhub.notifyhub_api.entity.enums.NotificationChannel;
import com.notifyhub.notifyhub_api.entity.enums.NotificationStatus;

import java.time.Instant;

public record NotificationResponse(
        Long id,
        Long reminderId,
        String title,
        String description,
        String category,
        NotificationChannel channel,
        NotificationStatus status,
        int attemptCount,
        Instant nextAttemptAt,
        Instant triggeredAt,
        Instant acknowledgedAt,
        String lastError,
        int snoozeMinutes
) {
    public static NotificationResponse from(Notification notification) {
        Reminder reminder = notification.getReminder();
        return new NotificationResponse(
                notification.getId(),
                reminder.getId(),
                reminder.getTitle(),
                reminder.getDescription(),
                reminder.getCategory(),
                notification.getChannel(),
                notification.getStatus(),
                notification.getAttemptCount(),
                notification.getNextAttemptAt(),
                notification.getTriggeredAt(),
                notification.getAcknowledgedAt(),
                notification.getLastError(),
                reminder.getSnoozeMinutes()
        );
    }
}
