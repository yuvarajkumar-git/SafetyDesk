package com.cts.safetydesk.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.cts.safetydesk.entity.User;
import com.cts.safetydesk.enums.Role;
import com.cts.safetydesk.enums.UserStatus;
import com.cts.safetydesk.repository.UserRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Configuration
public class AdminBootstrapConfig {

    @Bean
    CommandLineRunner bootstrapAdminUser(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${safetydesk.admin.username}") String username,
            @Value("${safetydesk.admin.password}") String password) {
        return args -> {
            if (userRepository.existsByEmail(username)) {
                log.info("Initial admin user already exists with username: {}", username);
                return;
            }

            User admin = User.builder()
                    .name("Admin")
                    .role(Role.ADMIN)
                    .email(username)
                    .phone(null)
                    .siteId(1L)
                    .departmentId(null)
                    .status(UserStatus.ACTIVE)
                    .password(passwordEncoder.encode(password))
                    .failedLoginAttempts(0)
                    .accountLocked(false)
                    .build();

            userRepository.save(admin);
            log.info("Initial admin user created with username: {}", username);
        };
    }
}
