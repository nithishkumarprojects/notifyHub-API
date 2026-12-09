package com.notifyhub.notifyhub_api.controller;

import com.notifyhub.notifyhub_api.dto.DeviceTokenResponse;
import com.notifyhub.notifyhub_api.dto.RegisterDeviceRequest;
import com.notifyhub.notifyhub_api.service.DeviceTokenService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/devices")
@RequiredArgsConstructor
public class DeviceTokenController {

    private final DeviceTokenService deviceTokenService;

    @PostMapping("/register")
    public ResponseEntity<DeviceTokenResponse> registerDevice(@Valid @RequestBody RegisterDeviceRequest req) {
        return ResponseEntity.ok(deviceTokenService.registerDevice(req));
    }

    @GetMapping
    public List<DeviceTokenResponse> getActiveDevices() {
        return deviceTokenService.getActiveDevices();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivateDevice(@PathVariable Long id) {
        deviceTokenService.deactivateDevice(id);
        return ResponseEntity.noContent().build();
    }
}
