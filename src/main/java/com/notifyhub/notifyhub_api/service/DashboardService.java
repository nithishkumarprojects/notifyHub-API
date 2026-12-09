package com.notifyhub.notifyhub_api.service;

import com.notifyhub.notifyhub_api.dto.DashboardSummaryResponse;
import com.notifyhub.notifyhub_api.entity.Notification;
import com.notifyhub.notifyhub_api.entity.Reminder;
import com.notifyhub.notifyhub_api.entity.User;
import com.notifyhub.notifyhub_api.entity.enums.NotificationStatus;
import com.notifyhub.notifyhub_api.entity.enums.ReminderStatus;
import com.notifyhub.notifyhub_api.repository.NotificationRepository;
import com.notifyhub.notifyhub_api.repository.ReminderRepository;
import com.notifyhub.notifyhub_api.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardService {

    private final ReminderRepository reminderRepository;
    private final NotificationRepository notificationRepository;
    private final CurrentUserService currentUserService;

    @Transactional(readOnly = true)
    public DashboardSummaryResponse getSummary() {
        User currentUser = currentUserService.getCurrentUser();

        List<Reminder> reminders = reminderRepository.findByUserId(currentUser.getId()).stream()
                .filter(r -> r.getStatus() != ReminderStatus.CANCELLED)
                .toList();

        Set<Long> snoozedReminderIds = notificationRepository
                .findByUserIdAndStatusInWithReminder(currentUser.getId(), List.of(NotificationStatus.SNOOZED))
                .stream()
                .map(Notification::getReminder)
                .map(Reminder::getId)
                .collect(Collectors.toSet());

        long snoozed = 0;
        long active = 0;
        long completed = 0;
        long recurring = 0;

        for (Reminder reminder : reminders) {
            if (reminder.isRecurring()) {
                recurring++;
            }
            if (snoozedReminderIds.contains(reminder.getId())) {
                snoozed++;
            } else if (reminder.getStatus() == ReminderStatus.ACTIVE) {
                active++;
            } else if (reminder.getStatus() == ReminderStatus.COMPLETED) {
                completed++;
            }
        }

        long total = active + snoozed + completed;
        log.info("[Dashboard:Summary] user={} total={} active={} snoozed={} completed={} recurring={}",
                currentUser.getId(), total, active, snoozed, completed, recurring);
        return new DashboardSummaryResponse(total, active, completed, snoozed, recurring);
    }
}
