package com.notifyhub.notifyhub_api.dto;

import com.notifyhub.notifyhub_api.entity.DeviceToken;
import com.notifyhub.notifyhub_api.entity.enums.DevicePlatform;

import java.time.Instant;

public record DeviceTokenResponse(
        Long id,
        String fcmToken,
        DevicePlatform platform,
        String deviceName,
        boolean active,
        Instant lastSeenAt
) {
    public static DeviceTokenResponse from(DeviceToken deviceToken) {
        return new DeviceTokenResponse(
                deviceToken.getId(),
                deviceToken.getFcmToken(),
                deviceToken.getPlatform(),
                deviceToken.getDeviceName(),
                deviceToken.isActive(),
                deviceToken.getLastSeenAt()
        );
    }
}
