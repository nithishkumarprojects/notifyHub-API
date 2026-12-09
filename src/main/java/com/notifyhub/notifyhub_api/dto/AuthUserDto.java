package com.notifyhub.notifyhub_api.dto;

import com.notifyhub.notifyhub_api.entity.User;

public record AuthUserDto(
        Long id,
        String name,
        String email,
        String timezone
) {
    public static AuthUserDto from(User user) {
        return new AuthUserDto(user.getId(), user.getName(), user.getEmail(), user.getTimezone());
    }
}
