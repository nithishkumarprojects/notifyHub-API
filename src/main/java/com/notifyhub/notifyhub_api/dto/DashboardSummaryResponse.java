package com.notifyhub.notifyhub_api.dto;

public record DashboardSummaryResponse(
        long totalReminders,
        long activeReminders,
        long completedReminders,
        long snoozedReminders,
        long recurringReminders
) {
}
