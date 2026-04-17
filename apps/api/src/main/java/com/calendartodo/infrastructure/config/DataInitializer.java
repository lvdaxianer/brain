package com.calendartodo.infrastructure.config;

import com.calendartodo.domain.entity.User;
import com.calendartodo.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.UUID;

/**
 * 数据初始化器
 * 在应用启动时创建默认用户
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "app.init-data.enabled", havingValue = "true", matchIfMissing = false)
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private static final String DEFAULT_EMAIL = "lvdaxianerplus@foxmail.com";
    private static final int PASSWORD_LENGTH = 16;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (!userRepository.existsByEmail(DEFAULT_EMAIL)) {
            String rawPassword = generateSecurePassword();

            User user = User.builder()
                    .id(UUID.randomUUID())
                    .email(DEFAULT_EMAIL)
                    .password(passwordEncoder.encode(rawPassword))
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            userRepository.save(user);

            log.info("========================================");
            log.info("  Default user created successfully!");
            log.info("  Email: {}", DEFAULT_EMAIL);
            log.info("  Password: {}", rawPassword);
            log.info("========================================");
        }
    }

    private String generateSecurePassword() {
        SecureRandom random = new SecureRandom();
        byte[] bytes = new byte[PASSWORD_LENGTH];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}