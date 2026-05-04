package com.order.app.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.order.app.enums.Role;
import com.order.app.model.User;
import com.order.app.repo.UserRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {

        if (userRepository.findByEmail("patidarprachi145@gmail.com").isPresent()) {
            System.out.println("⚠️ Admin already exists, skipping seeding...");
            return;
        }

        // 🔹 Create Admin
        User admin = User.builder()
                .username("Admin")
                .email("patidarprachi145@gmail.com")
                .passwordHash(passwordEncoder.encode("123456"))
                .role(Role.ADMIN)
                .blocked(false)
                .build();

        userRepository.save(admin);

        System.out.println("✅ Admin user seeded successfully!");
    }
}