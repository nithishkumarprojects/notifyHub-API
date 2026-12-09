package com.notifyhub.notifyhub_api.dto;

public record AuthResponse(
        String token,
        AuthUserDto user
) {
}
