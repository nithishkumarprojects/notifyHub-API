package com.notifyhub.notifyhub_api.service;

import com.notifyhub.notifyhub_api.entity.Reminder;
import com.notifyhub.notifyhub_api.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender javaMailSender;

    @Value("${spring.mail.username:}")
    private String fromAddress;

    /**
     * Sends a reminder email to the user.
     *
     * @return null on success, or the error message on failure.
     */
    public String sendReminderEmail(Reminder reminder, User user) {
        String body = (reminder.getDescription() != null && !reminder.getDescription().isBlank())
                ? reminder.getDescription()
                : "Reminder is due!";
        return sendEmail(user.getEmail(), reminder.getTitle(), body);
    }

    public void sendFailureEmail(Reminder reminder, User user, String lastError) {
        String subject = "Notification Failed: " + reminder.getTitle();
        String body = "We could not deliver your notification for \"" + reminder.getTitle()
                + "\" after 3 attempts."
                + (lastError != null && !lastError.isBlank() ? "\n\nLast error: " + lastError : "");

        String error = sendEmail(user.getEmail(), subject, body);
        if (error == null) {
            log.info("[Email] Sent failure alert to={} reminder={}", user.getEmail(), reminder.getId());
        }
    }

    public String sendOtpEmail(String toEmail, String otp) {
        String subject = "NotifyHub Password Reset Code";
        String body = "Your password reset code is: " + otp + "\n\nThis code expires in 15 minutes.";
        return sendEmail(toEmail, subject, body);
    }

    private String sendEmail(String toEmail, String subject, String body) {
        if (toEmail == null || toEmail.isBlank()) {
            log.warn("[Email] Skipped: user email is missing");
            return "User email address is missing";
        }

        SimpleMailMessage message = new SimpleMailMessage();
        if (fromAddress != null && !fromAddress.isBlank()) {
            message.setFrom(fromAddress);
        }
        message.setTo(toEmail);
        message.setSubject(subject);
        message.setText(body);

        try {
            javaMailSender.send(message);
            log.info("[Email] Sent to={} subject=\"{}\"", toEmail, subject);
            return null;
        } catch (MailException e) {
            log.warn("[Email] Failed to={} reason={}", toEmail, e.getMessage());
            return e.getMessage();
        }
    }
}
