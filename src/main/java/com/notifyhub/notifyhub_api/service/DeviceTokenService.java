package com.notifyhub.notifyhub_api.service;

import com.notifyhub.notifyhub_api.dto.DeviceTokenResponse;
import com.notifyhub.notifyhub_api.dto.RegisterDeviceRequest;
import com.notifyhub.notifyhub_api.entity.DeviceToken;
import com.notifyhub.notifyhub_api.entity.User;
import com.notifyhub.notifyhub_api.repository.DeviceTokenRepository;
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
public class DeviceTokenService {

    private static final int MAX_DEVICE_NAME_LENGTH = 100;

    private final DeviceTokenRepository deviceTokenRepository;
    private final CurrentUserService currentUserService;

    @Transactional
    public DeviceTokenResponse registerDevice(RegisterDeviceRequest req) {
        User user = currentUserService.getCurrentUser();

        DeviceToken deviceToken = deviceTokenRepository.findByFcmToken(req.fcmToken())
                .orElseGet(DeviceToken::new);

        deviceToken.setUser(user);
        deviceToken.setFcmToken(req.fcmToken());
        deviceToken.setPlatform(req.platform());
        deviceToken.setDeviceName(truncate(req.deviceName(), MAX_DEVICE_NAME_LENGTH));
        deviceToken.setActive(true);
        deviceToken.setLastSeenAt(Instant.now());

        DeviceToken saved = deviceTokenRepository.save(deviceToken);
        log.info("[Device:Register] id={} user={} platform={}", saved.getId(), user.getId(), saved.getPlatform());
        return DeviceTokenResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<DeviceTokenResponse> getActiveDevices() {
        User user = currentUserService.getCurrentUser();
        List<DeviceTokenResponse> list = deviceTokenRepository.findByUserIdAndActiveTrue(user.getId()).stream()
                .map(DeviceTokenResponse::from)
                .toList();
        log.info("[Device:List] user={} count={}", user.getId(), list.size());
        return list;
    }

    @Transactional
    public void deactivateDevice(Long id) {
        User user = currentUserService.getCurrentUser();
        DeviceToken deviceToken = deviceTokenRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Device token not found with id: " + id));
        if (!deviceToken.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("You do not have access to this device token");
        }
        deviceToken.setActive(false);
        deviceTokenRepository.save(deviceToken);
        log.info("[Device:Deactivate] id={} user={}", id, user.getId());
    }

    private String truncate(String value, int maxLength) {
        if (value == null || value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength);
    }
}
