package com.notifyhub.notifyhub_api.service;

import com.notifyhub.notifyhub_api.dto.*;
import com.notifyhub.notifyhub_api.entity.PasswordResetToken;
import com.notifyhub.notifyhub_api.entity.User;
import com.notifyhub.notifyhub_api.repository.PasswordResetTokenRepository;
import com.notifyhub.notifyhub_api.repository.UserRepository;
import com.notifyhub.notifyhub_api.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private static final int OTP_EXPIRATION_MINUTES = 15;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final EmailService emailService;

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        String email = req.email().trim().toLowerCase();
        if (userRepository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("Email is already registered");
        }

        User user = new User();
        user.setName(req.name().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setTimezone(req.timezone().trim());

        User saved = userRepository.save(user);
        String token = jwtService.generateToken(saved);
        log.info("[Auth:Register] user={} email={}", saved.getId(), saved.getEmail());
        return new AuthResponse(token, AuthUserDto.from(saved));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {
        String email = req.email().trim().toLowerCase();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid email or password");
        }

        String token = jwtService.generateToken(user);
        log.info("[Auth:Login] user={} email={}", user.getId(), user.getEmail());
        return new AuthResponse(token, AuthUserDto.from(user));
    }

    @Transactional
    public MessageResponse forgotPassword(ForgotPasswordRequest req) {
        String email = req.email().trim().toLowerCase();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("No account found with that email"));

        String otp = String.format("%06d", SECURE_RANDOM.nextInt(1_000_000));
        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setUser(user);
        resetToken.setOtp(otp);
        resetToken.setExpiresAt(Instant.now().plus(OTP_EXPIRATION_MINUTES, ChronoUnit.MINUTES));
        resetToken.setUsed(false);
        passwordResetTokenRepository.save(resetToken);

        String error = emailService.sendOtpEmail(user.getEmail(), otp);
        if (error != null) {
            throw new IllegalArgumentException("Failed to send reset code: " + error);
        }

        log.info("[Auth:ForgotPassword] email={}", user.getEmail());
        return new MessageResponse("Reset code sent to your email.");
    }

    @Transactional
    public MessageResponse resetPassword(ResetPasswordRequest req) {
        String email = req.email().trim().toLowerCase();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or OTP"));

        PasswordResetToken token = passwordResetTokenRepository
                .findTopByUserAndOtpAndUsedFalseOrderByCreatedAtDesc(user, req.otp().trim())
                .orElseThrow(() -> new IllegalArgumentException("Invalid or expired OTP"));

        if (!token.getExpiresAt().isAfter(Instant.now())) {
            throw new IllegalArgumentException("OTP has expired");
        }

        user.setPasswordHash(passwordEncoder.encode(req.newPassword()));
        userRepository.save(user);

        token.setUsed(true);
        passwordResetTokenRepository.save(token);

        log.info("[Auth:ResetPassword] user={}", user.getId());
        return new MessageResponse("Password updated successfully.");
    }
}
