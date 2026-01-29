package com.event.ticketing.event_ticketing_system.config;

import com.event.ticketing.event_ticketing_system.model.Role;
import com.event.ticketing.event_ticketing_system.model.User;
import com.event.ticketing.event_ticketing_system.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value; // ✅ CORRECT IMPORT
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
public class AdminInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${admin.email}")
    private String adminEmail;

    @Value("${admin.password}")
    private String adminPassword;

    @Override
    public void run(String... args) {

        if (userRepository.findByEmail(adminEmail).isPresent()) {
            return; // Admin already exists
        }

        User admin = User.builder()
                .name("Super Admin")
                .email(adminEmail)
                .password(passwordEncoder.encode(adminPassword))
                .roles(Set.of(Role.ROLE_ADMIN))
                .active(true)
                .build();

        userRepository.save(admin);

        System.out.println("✅ Admin user created");
    }
}
