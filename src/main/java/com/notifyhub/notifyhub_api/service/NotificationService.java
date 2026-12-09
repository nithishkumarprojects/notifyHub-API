package com.notifyhub.notifyhub_api.service;

import com.notifyhub.notifyhub_api.dto.NotificationResponse;
import com.notifyhub.notifyhub_api.dto.SnoozeNotificationRequest;
import com.notifyhub.notifyhub_api.entity.Notification;
import com.notifyhub.notifyhub_api.entity.Reminder;
import com.notifyhub.notifyhub_api.entity.User;
import com.notifyhub.notifyhub_api.entity.enums.IntervalUnit;
import com.notifyhub.notifyhub_api.entity.enums.NotificationStatus;
import com.notifyhub.notifyhub_api.entity.enums.ReminderStatus;
import com.notifyhub.notifyhub_api.repository.NotificationRepository;
import com.notifyhub.notifyhub_api.repository.ReminderRepository;
import com.notifyhub.notifyhub_api.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private static final int DEFAULT_SNOOZE_MINUTES = 10;
    private static final List<NotificationStatus> VISIBLE_STATUSES = List.of(
            NotificationStatus.PENDING,
            NotificationStatus.SNOOZED,
            NotificationStatus.COMPLETED
    );

    private final NotificationRepository notificationRepository;
    private final ReminderRepository reminderRepository;
    private final CurrentUserService currentUserService;

    @Transactional(readOnly = true)
    public List<NotificationResponse> getNotifications() {
        User currentUser = currentUserService.getCurrentUser();
        List<NotificationResponse> list = notificationRepository
                .findByUserIdAndStatusInWithReminder(currentUser.getId(), VISIBLE_STATUSES)
                .stream()
                .map(NotificationResponse::from)
                .toList();
        log.info("[Notification:List] user={} count={}", currentUser.getId(), list.size());
        return list;
    }

    @Transactional
    public NotificationResponse acknowledge(Long id) {
        Notification notification = findOwnedNotificationOrThrow(id);
        notification.setStatus(NotificationStatus.COMPLETED);
        notification.setAcknowledgedAt(Instant.now());
        notification.setNextAttemptAt(null);

        Reminder reminder = notification.getReminder();
        if (!reminder.isRecurring() && reminder.getStatus() == ReminderStatus.ACTIVE) {
            reminder.setStatus(ReminderStatus.COMPLETED);
            reminder.setNextTriggerAt(null);
            reminderRepository.save(reminder);
        }

        Notification saved = notificationRepository.save(notification);
        log.info("[Notification:Acknowledge] id={} user={} reminder={}",
                saved.getId(), saved.getUser().getId(), reminder.getId());
        return NotificationResponse.from(saved);
    }

    @Transactional
    public NotificationResponse snooze(Long id, SnoozeNotificationRequest req) {
        Notification notification = findOwnedNotificationOrThrow(id);
        int minutes = resolveSnoozeMinutes(req, notification.getReminder());
        Instant nextAttemptAt = Instant.now().plus(minutes, ChronoUnit.MINUTES);

        notification.setStatus(NotificationStatus.SNOOZED);
        notification.setNextAttemptAt(nextAttemptAt);

        Notification saved = notificationRepository.save(notification);
        log.info("[Notification:Snooze] id={} user={} minutes={} nextAttemptAt={}",
                saved.getId(), saved.getUser().getId(), minutes, nextAttemptAt);
        return NotificationResponse.from(saved);
    }

    private Notification findOwnedNotificationOrThrow(Long id) {
        User currentUser = currentUserService.getCurrentUser();
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Notification not found with id: " + id));
        if (!notification.getUser().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("You do not have access to this notification");
        }
        return notification;
    }

    private int resolveSnoozeMinutes(SnoozeNotificationRequest req, Reminder reminder) {
        if (req != null && req.snoozeMinutes() != null && req.snoozeMinutes() > 0) {
            return req.snoozeMinutes();
        }
        if (req != null && req.snoozeValue() != null && req.snoozeValue() > 0) {
            return toMinutes(req.snoozeValue(), req.snoozeUnit());
        }
        return reminder.getSnoozeMinutes() > 0 ? reminder.getSnoozeMinutes() : DEFAULT_SNOOZE_MINUTES;
    }

    private int toMinutes(int value, IntervalUnit unit) {
        if (unit == null) {
            return value;
        }
        return switch (unit) {
            case MINUTES -> value;
            case HOURS -> value * 60;
            case DAYS -> value * 60 * 24;
            case WEEKS -> value * 60 * 24 * 7;
            case MONTHS -> value * 60 * 24 * 30;
            case YEARS -> value * 60 * 24 * 365;
        };
    }
}
