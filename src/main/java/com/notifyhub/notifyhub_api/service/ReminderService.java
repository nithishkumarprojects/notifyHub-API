package com.notifyhub.notifyhub_api.service;

import com.notifyhub.notifyhub_api.dto.CreateReminderRequest;
import com.notifyhub.notifyhub_api.dto.ReminderResponse;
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
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReminderService {

    private static final int DEFAULT_SNOOZE_MINUTES = 10;

    private final ReminderRepository reminderRepository;
    private final NotificationRepository notificationRepository;
    private final CurrentUserService currentUserService;

    @Transactional
    public ReminderResponse createReminder(CreateReminderRequest req) {
        User owner = currentUserService.getCurrentUser();
        validateRequest(req);

        Reminder reminder = new Reminder();
        reminder.setUser(owner);
        applyRequestToReminder(req, reminder);
        reminder.setStatus(ReminderStatus.ACTIVE);
        reminder.setNextTriggerAt(req.scheduledAt());

        Reminder saved = reminderRepository.save(reminder);
        log.info("[Reminder:Create] id={} user={} title=\"{}\" channel={} scheduledAt={}",
                saved.getId(), owner.getId(), saved.getTitle(), saved.getChannel(), saved.getScheduledAt());
        return ReminderResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<ReminderResponse> getAllReminders() {
        User currentUser = currentUserService.getCurrentUser();
        List<ReminderResponse> list = reminderRepository.findByUserId(currentUser.getId()).stream()
                .map(ReminderResponse::from)
                .toList();
        log.info("[Reminder:List] user={} count={}", currentUser.getId(), list.size());
        return list;
    }

    @Transactional(readOnly = true)
    public ReminderResponse getReminderById(Long id) {
        Reminder reminder = findOwnedReminderOrThrow(id);
        log.info("[Reminder:Get] id={} user={}", reminder.getId(), reminder.getUser().getId());
        return ReminderResponse.from(reminder);
    }

    @Transactional
    public ReminderResponse updateReminder(Long id, CreateReminderRequest req) {
        Reminder reminder = findOwnedReminderOrThrow(id);
        validateRequest(req);

        applyRequestToReminder(req, reminder);
        reminder.setStatus(ReminderStatus.ACTIVE);
        reminder.setNextTriggerAt(req.scheduledAt());

        Reminder saved = reminderRepository.save(reminder);
        log.info("[Reminder:Update] id={} user={} title=\"{}\" scheduledAt={}",
                saved.getId(), saved.getUser().getId(), saved.getTitle(), saved.getScheduledAt());
        return ReminderResponse.from(saved);
    }

    @Transactional
    public void cancelReminder(Long id) {
        Reminder reminder = findOwnedReminderOrThrow(id);
        reminder.setStatus(ReminderStatus.CANCELLED);
        reminder.setNextTriggerAt(null);
        reminderRepository.save(reminder);

        List<Notification> unresolved = notificationRepository.findByReminderIdAndStatusIn(
                id, List.of(NotificationStatus.PENDING, NotificationStatus.SNOOZED)
        );
        for (Notification notification : unresolved) {
            notification.setStatus(NotificationStatus.CANCELLED);
            notification.setNextAttemptAt(null);
        }
        if (!unresolved.isEmpty()) {
            notificationRepository.saveAll(unresolved);
        }
        log.info("[Reminder:Cancel] id={} user={} cancelledNotifications={}",
                id, reminder.getUser().getId(), unresolved.size());
    }

    private Reminder findOwnedReminderOrThrow(Long id) {
        User currentUser = currentUserService.getCurrentUser();
        Reminder reminder = reminderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Reminder not found with id: " + id));
        if (!reminder.getUser().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("You do not have access to this reminder");
        }
        return reminder;
    }

    private void applyRequestToReminder(CreateReminderRequest req, Reminder reminder) {
        reminder.setTitle(req.title());
        reminder.setDescription(req.description());
        reminder.setCategory(resolveCategory(req));
        reminder.setChannel(req.channel());
        reminder.setScheduledAt(req.scheduledAt());
        reminder.setTimezone(req.timezone());

        boolean recurring = req.isRecurring() || req.recurrenceType() != null;
        reminder.setRecurring(recurring);
        reminder.setRecurrenceType(recurring ? req.recurrenceType() : null);
        reminder.setRecurrenceInterval(recurring ? req.recurrenceInterval() : null);
        reminder.setSnoozeMinutes(resolveSnoozeMinutes(req));
    }

    private String resolveCategory(CreateReminderRequest req) {
        if ("Other".equalsIgnoreCase(req.category()) && req.customCategory() != null && !req.customCategory().isBlank()) {
            return req.customCategory().trim();
        }
        return req.category();
    }

    private int resolveSnoozeMinutes(CreateReminderRequest req) {
        if (req.snoozeMinutes() != null && req.snoozeMinutes() > 0) {
            return req.snoozeMinutes();
        }
        if (req.snoozeValue() != null && req.snoozeValue() > 0) {
            return toMinutes(req.snoozeValue(), req.snoozeUnit());
        }
        return DEFAULT_SNOOZE_MINUTES;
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

    private void validateRequest(CreateReminderRequest req) {
        if (!req.scheduledAt().isAfter(Instant.now())) {
            throw new IllegalArgumentException("scheduledAt must be in the future");
        }
        if ("Other".equalsIgnoreCase(req.category())
                && (req.customCategory() == null || req.customCategory().isBlank())) {
            throw new IllegalArgumentException("customCategory is required when category is Other");
        }
    }
}
