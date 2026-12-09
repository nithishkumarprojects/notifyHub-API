package com.notifyhub.notifyhub_api.dto;

import com.notifyhub.notifyhub_api.entity.Reminder;
import com.notifyhub.notifyhub_api.entity.enums.NotificationChannel;
import com.notifyhub.notifyhub_api.entity.enums.RecurrenceType;
import com.notifyhub.notifyhub_api.entity.enums.ReminderStatus;

import java.time.Instant;

public record ReminderResponse(
        Long id,
        String title,
        String description,
        String category,
        NotificationChannel channel,
        Instant scheduledAt,
        Instant nextTriggerAt,
        String timezone,
        boolean isRecurring,
        RecurrenceType recurrenceType,
        Integer recurrenceInterval,
        int snoozeMinutes,
        ReminderStatus status,
        Instant createdAt
) {
    public static ReminderResponse from(Reminder reminder) {
        return new ReminderResponse(
                reminder.getId(),
                reminder.getTitle(),
                reminder.getDescription(),
                reminder.getCategory(),
                reminder.getChannel(),
                reminder.getScheduledAt(),
                reminder.getNextTriggerAt(),
                reminder.getTimezone(),
                reminder.isRecurring(),
                reminder.getRecurrenceType(),
                reminder.getRecurrenceInterval(),
                reminder.getSnoozeMinutes(),
                reminder.getStatus(),
                reminder.getCreatedAt()
        );
    }
}
