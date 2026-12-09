package com.notifyhub.notifyhub_api.service;

import com.notifyhub.notifyhub_api.entity.DeviceToken;
import com.notifyhub.notifyhub_api.entity.Notification;
import com.notifyhub.notifyhub_api.entity.Reminder;
import com.notifyhub.notifyhub_api.entity.User;
import com.notifyhub.notifyhub_api.entity.enums.NotificationStatus;
import com.notifyhub.notifyhub_api.repository.DeviceTokenRepository;
import com.notifyhub.notifyhub_api.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationDispatcherService {

    private final NotificationRepository notificationRepository;
    private final DeviceTokenRepository deviceTokenRepository;
    private final FcmPushService fcmPushService;
    private final EmailService emailService;

    @Transactional
    public void createPendingNotification(Reminder reminder) {
        Instant now = Instant.now();
        Notification notification = new Notification();
        notification.setReminder(reminder);
        notification.setUser(reminder.getUser());
        notification.setChannel(reminder.getChannel());
        notification.setStatus(NotificationStatus.PENDING);
        notification.setAttemptCount(0);
        notification.setTriggeredAt(now);
        notification.setNextAttemptAt(null);
        notification = notificationRepository.save(notification);

        processAttempt(notification);
    }

    @Transactional
    public void processAttempt(Notification notification) {
        Reminder reminder = notification.getReminder();
        User user = notification.getUser();

        notification.setAttemptCount(notification.getAttemptCount() + 1);
        String error = switch (notification.getChannel()) {
            case MOBILE_PUSH -> sendMobilePush(reminder, notification, user);
            case EMAIL -> emailService.sendReminderEmail(reminder, user);
        };

        notification.setLastError(error);
        notification.setStatus(NotificationStatus.PENDING);
        notification.setNextAttemptAt(null);
        notificationRepository.save(notification);
    }

    private String sendMobilePush(Reminder reminder, Notification notification, User user) {
        List<DeviceToken> activeTokens = deviceTokenRepository.findByUserIdAndActiveTrue(user.getId());
        if (activeTokens.isEmpty()) {
            log.info("[Dispatch] No active devices for user={} reminder={}", user.getId(), reminder.getId());
            return "No active device tokens found";
        }

        String lastError = null;
        boolean anySent = false;
        for (DeviceToken token : activeTokens) {
            String error = fcmPushService.sendToDevice(reminder, notification, token);
            if (error == null) {
                anySent = true;
            } else {
                lastError = error;
            }
        }
        return anySent ? null : lastError;
    }
}
