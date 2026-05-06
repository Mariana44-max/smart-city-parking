package com.smartcity.parking.config;

import com.smartcity.parking.model.Role;
import com.smartcity.parking.model.User;
import com.smartcity.parking.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Seeds a default ADMIN account on application startup so the system is
 * usable out of the box. Credentials come from environment variables and
 * default to admin@smartcity.com / admin123. If the user already exists
 * its role is upgraded to ADMIN (idempotent on every restart).
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email:admin@smartcity.com}")
    private String adminEmail;

    @Value("${app.admin.password:admin123}")
    private String adminPassword;

    @Value("${app.admin.name:Administrator}")
    private String adminName;

    @Override
    public void run(String... args) {
        userRepository.findByEmail(adminEmail).ifPresentOrElse(
                existing -> {
                    if (existing.getRole() != Role.ADMIN) {
                        existing.setRole(Role.ADMIN);
                        userRepository.save(existing);
                        log.info("Promoted existing user {} to ADMIN", adminEmail);
                    }
                },
                () -> {
                    User admin = User.builder()
                            .name(adminName)
                            .email(adminEmail)
                            .password(passwordEncoder.encode(adminPassword))
                            .role(Role.ADMIN)
                            .build();
                    userRepository.save(admin);
                    log.info("Seeded default ADMIN user {}", adminEmail);
                }
        );
    }
}
