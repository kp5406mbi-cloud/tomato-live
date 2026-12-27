package com.tomato.config;

import com.tomato.entity.AppUser;
import com.tomato.enums.Role;
import com.tomato.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminInitializer {

    @Bean
    public CommandLineRunner initializeAdmin(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.email:}") String adminEmail,
            @Value("${app.admin.password:}") String adminPassword
    ) {
        return args -> {

            if (adminEmail.isBlank() || adminPassword.isBlank()) {
                System.out.println(
                        "Admin initialization skipped: credentials not configured."
                );
                return;
            }

            String email = adminEmail.trim().toLowerCase();

            if (userRepository.existsByEmail(email)) {
                System.out.println(
                        "Admin account already exists. Skipping initialization."
                );
                return;
            }

            AppUser admin = new AppUser();

            admin.setFullName("System Administrator");
            admin.setEmail(email);
            admin.setPassword(passwordEncoder.encode(adminPassword));
            admin.setRole(Role.ADMIN);
            admin.setEnabled(true);

            userRepository.save(admin);

            System.out.println("Initial administrator account created.");
        };
    }
}