package com.notifyhub.notifyhub_api.scheduler;

import com.notifyhub.notifyhub_api.entity.Reminder;
import com.notifyhub.notifyhub_api.entity.enums.ReminderStatus;
import com.notifyhub.notifyhub_api.repository.ReminderRepository;
import com.notifyhub.notifyhub_api.service.NotificationDispatcherService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReminderScheduler {

    private final ReminderRepository reminderRepository;
    private final NotificationDispatcherService notificationDispatcherService;

    @Scheduled(fixedDelay = 15000)
    @Transactional
    public void processDueReminders() {
        List<Reminder> dueReminders = reminderRepository.findByStatusAndNextTriggerAtLessThanEqual(
                ReminderStatus.ACTIVE, Instant.now()
        );

        for (Reminder reminder : dueReminders) {
            log.info("[ReminderScheduler] Triggering reminder={} title=\"{}\"", reminder.getId(), reminder.getTitle());
            notificationDispatcherService.createPendingNotification(reminder);

            if (!reminder.isRecurring() || reminder.getRecurrenceType() == null) {
                reminder.setNextTriggerAt(null);
            } else {
                reminder.setNextTriggerAt(calculateNextTrigger(reminder));
            }
            reminderRepository.save(reminder);
        }
    }

    private Instant calculateNextTrigger(Reminder reminder) {
        ZoneId zoneId = resolveZoneId(reminder.getTimezone());
        Instant base = reminder.getNextTriggerAt() != null ? reminder.getNextTriggerAt() : Instant.now();
        ZonedDateTime current = base.atZone(zoneId);
        int interval = (reminder.getRecurrenceInterval() != null && reminder.getRecurrenceInterval() > 0)
                ? reminder.getRecurrenceInterval()
                : 1;

        return switch (reminder.getRecurrenceType()) {
            case HOURLY -> current.plusHours(interval).toInstant();
            case DAILY -> current.plusDays(interval).toInstant();
            case WEEKLY -> current.plusWeeks(interval).toInstant();
            case MONTHLY -> current.plusMonths(interval).toInstant();
            case YEARLY -> current.plusYears(interval).toInstant();
        };
    }

    private ZoneId resolveZoneId(String timezone) {
        try {
            return ZoneId.of(timezone);
        } catch (Exception e) {
            return ZoneOffset.UTC;
        }
    }
}
