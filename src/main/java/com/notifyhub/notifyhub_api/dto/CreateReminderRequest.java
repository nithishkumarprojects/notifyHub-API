package com.notifyhub.notifyhub_api.dto;

import com.notifyhub.notifyhub_api.entity.enums.IntervalUnit;
import com.notifyhub.notifyhub_api.entity.enums.NotificationChannel;
import com.notifyhub.notifyhub_api.entity.enums.RecurrenceType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record CreateReminderRequest(
        @NotBlank @Size(max = 100) String title,
        @Size(max = 500) String description,
        @NotBlank String category,
        String customCategory,
        @NotNull Instant scheduledAt,
        @NotBlank String timezone,
        @NotNull NotificationChannel channel,
        boolean isRecurring,
        RecurrenceType recurrenceType,
        Integer recurrenceInterval,
        Integer snoozeMinutes,
        Integer snoozeValue,
        IntervalUnit snoozeUnit
) {
}
