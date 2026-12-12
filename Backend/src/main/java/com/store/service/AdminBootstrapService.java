package com.store.service;

import com.store.entity.User;
import com.store.enums.Role;
import com.store.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminBootstrapService implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${ADMIN_USERNAME:}")
    private String username;

    @Value("${ADMIN_EMAIL:}")
    private String email;

    @Value("${ADMIN_PHONE:}")
    private String phone;

    @Value("${ADMIN_PASSWORD:}")
    private String password;

    public AdminBootstrapService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        if (userRepository.existsByRole(Role.ADMIN)) {
            return;
        }

        if (username.isBlank() || password.isBlank()) {
            System.out.println(
                    "ADMIN bootstrap skipped: configure ADMIN_USERNAME and ADMIN_PASSWORD.");
            return;
        }

        User admin = new User();
        admin.setUsername(username);
        admin.setEmail(email.isBlank() ? null : email.trim());
        admin.setPhone(phone.isBlank() ? null : phone.trim());
        admin.setPassword(passwordEncoder.encode(password));
        admin.setRole(Role.ADMIN);
        admin.setActive(true);

        userRepository.save(admin);

        System.out.println("Initial ADMIN account created successfully.");
    }
}