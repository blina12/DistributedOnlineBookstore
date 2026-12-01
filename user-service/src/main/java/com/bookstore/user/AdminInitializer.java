package com.bookstore.user;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminInitializer implements CommandLineRunner {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final String adminEmail;
    private final String adminPassword;

    public AdminInitializer(UserRepository users,
                            PasswordEncoder encoder,
                            @Value("${admin.email}") String adminEmail,
                            @Value("${admin.password}") String adminPassword) {
        this.users = users;
        this.encoder = encoder;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args) {
        String email = adminEmail.trim().toLowerCase();

        if (!users.existsByEmail(email)) {
            users.save(new User(
                    email,
                    encoder.encode(adminPassword),
                    "Administrator",
                    Role.ADMIN
            ));
        }
    }
}