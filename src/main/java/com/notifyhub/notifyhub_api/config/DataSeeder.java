package com.notifyhub.notifyhub_api.config;

import com.notifyhub.notifyhub_api.entity.User;
import com.notifyhub.notifyhub_api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            User demoUser = new User();
            demoUser.setName("Demo User");
            demoUser.setEmail("demo@notifyhub.local");
            demoUser.setPasswordHash(passwordEncoder.encode("demo123"));
            demoUser.setTimezone("Asia/Kolkata");

            userRepository.save(demoUser);
        }
    }
}