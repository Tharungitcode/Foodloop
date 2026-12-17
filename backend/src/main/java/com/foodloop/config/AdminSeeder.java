package com.foodloop.config;

import com.foodloop.entity.Role;
import com.foodloop.entity.User;
import com.foodloop.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Admins cannot register themselves. On startup this creates one admin account
 * (if it does not exist yet) using the values from application.properties.
 */
@Component
public class AdminSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${foodloop.admin.email:admin@foodloop.com}")
    private String adminEmail;

    @Value("${foodloop.admin.password:Admin@12345}")
    private String adminPassword;

    public AdminSeeder(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        String email = adminEmail.trim().toLowerCase();
        if (!userRepository.existsByEmail(email)) {
            User admin = new User("FoodLoop Admin", email,
                    passwordEncoder.encode(adminPassword), Role.ADMIN, "9999999999");
            userRepository.save(admin);
            System.out.println(">>> Admin account created: " + email);
        }
    }
}
