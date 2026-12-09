package com.notifyhub.notifyhub_api.dto;

import com.notifyhub.notifyhub_api.entity.enums.DevicePlatform;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RegisterDeviceRequest(
        @NotBlank String fcmToken,
        @NotNull DevicePlatform platform,
        String deviceName
) {
}
