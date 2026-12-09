package com.notifyhub.notifyhub_api.service;

import com.google.firebase.FirebaseApp;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.MessagingErrorCode;
import com.notifyhub.notifyhub_api.entity.DeviceToken;
import com.notifyhub.notifyhub_api.entity.Notification;
import com.notifyhub.notifyhub_api.entity.Reminder;
import com.notifyhub.notifyhub_api.repository.DeviceTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class FcmPushService {

    private final DeviceTokenRepository deviceTokenRepository;

    /**
     * Sends an FCM push message to a single device.
     *
     * @return null on success, or the error message on failure.
     */
    public String sendToDevice(Reminder reminder, Notification notification, DeviceToken deviceToken) {
        if (FirebaseApp.getApps().isEmpty()) {
            log.error("[FCM] Skipped notification={} device={}: FirebaseApp not initialized",
                    notification.getId(), deviceToken.getId());
            return "FirebaseApp is not initialized";
        }

        String body = (reminder.getDescription() != null && !reminder.getDescription().isBlank())
                ? reminder.getDescription()
                : "Reminder is due!";

        Message message = Message.builder()
                .setToken(deviceToken.getFcmToken())
                .setNotification(
                        com.google.firebase.messaging.Notification.builder()
                                .setTitle(reminder.getTitle())
                                .setBody(body)
                                .build()
                )
                .putData("reminderId", String.valueOf(reminder.getId()))
                .putData("notificationId", String.valueOf(notification.getId()))
                .build();

        try {
            String messageId = FirebaseMessaging.getInstance().send(message);
            log.info("[FCM] Sent notification={} device={} messageId={}",
                    notification.getId(), deviceToken.getId(), messageId);
            return null;
        } catch (FirebaseMessagingException e) {
            log.warn("[FCM] Failed notification={} device={} code={} reason={}",
                    notification.getId(), deviceToken.getId(), e.getMessagingErrorCode(), e.getMessage());

            MessagingErrorCode errorCode = e.getMessagingErrorCode();
            if (errorCode == MessagingErrorCode.UNREGISTERED || errorCode == MessagingErrorCode.INVALID_ARGUMENT) {
                deviceToken.setActive(false);
                deviceTokenRepository.save(deviceToken);
                log.info("[FCM] Deactivated invalid device={}", deviceToken.getId());
            }
            return e.getMessage();
        }
    }
}
