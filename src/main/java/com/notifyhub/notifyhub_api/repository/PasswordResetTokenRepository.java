package com.notifyhub.notifyhub_api.repository;

import com.notifyhub.notifyhub_api.entity.PasswordResetToken;
import com.notifyhub.notifyhub_api.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {

    Optional<PasswordResetToken> findTopByUserAndOtpAndUsedFalseOrderByCreatedAtDesc(User user, String otp);
}
