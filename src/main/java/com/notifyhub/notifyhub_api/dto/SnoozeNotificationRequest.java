package com.notifyhub.notifyhub_api.dto;

import com.notifyhub.notifyhub_api.entity.enums.IntervalUnit;

public record SnoozeNotificationRequest(
        Integer snoozeMinutes,
        Integer snoozeValue,
        IntervalUnit snoozeUnit
) {
}
