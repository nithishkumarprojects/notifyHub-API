package com.notifyhub.notifyhub_api.scheduler;

import com.notifyhub.notifyhub_api.entity.Notification;
import com.notifyhub.notifyhub_api.entity.enums.NotificationStatus;
import com.notifyhub.notifyhub_api.repository.NotificationRepository;
import com.notifyhub.notifyhub_api.service.NotificationDispatcherService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationRepetitionScheduler {

    private final NotificationRepository notificationRepository;
    private final NotificationDispatcherService notificationDispatcherService;

    @Scheduled(fixedDelay = 15000)
    @Transactional
    public void processSnoozedNotifications() {
        List<Notification> dueNotifications = notificationRepository.findByStatusAndNextAttemptAtLessThanEqual(
                NotificationStatus.SNOOZED, Instant.now()
        );

        for (Notification notification : dueNotifications) {
            log.info("[NotificationScheduler] Sending snoozed notification={} attempt={}",
                    notification.getId(), notification.getAttemptCount() + 1);
            notificationDispatcherService.processAttempt(notification);
        }
    }
}
