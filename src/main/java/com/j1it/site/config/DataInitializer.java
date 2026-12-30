package com.j1it.site.config;

import com.j1it.site.mapper.AdminUserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Creates the initial administrator account when none exists and prepares the upload directory.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final AdminUserMapper adminUserMapper;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.initial-admin-username:admin}")
    private String initialUsername;

    @Value("${app.initial-admin-password:admin1234!}")
    private String initialPassword;

    @Value("${app.upload-dir:./uploads}")
    private String uploadDir;

    @Override
    public void run(String... args) throws Exception {
        Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(uploadPath);
        Files.createDirectories(uploadPath.resolve("uploads"));

        if (adminUserMapper.count() == 0) {
            adminUserMapper.insert(initialUsername, passwordEncoder.encode(initialPassword), "관리자");
            log.info("Initial admin account created: {}", initialUsername);
        }
    }
}
