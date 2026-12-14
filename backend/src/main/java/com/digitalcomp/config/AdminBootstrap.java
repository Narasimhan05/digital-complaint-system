package com.digitalcomp.config;

import com.digitalcomp.entity.User;
import com.digitalcomp.enums.Role;
import com.digitalcomp.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Component
public class AdminBootstrap implements ApplicationRunner {
    private static final Logger logger = LoggerFactory.getLogger(AdminBootstrap.class);

    private final UserRepository users;
    private final PasswordEncoder passwords;
    private final String email;
    private final String password;

    public AdminBootstrap(UserRepository users, PasswordEncoder passwords,
                          @Value("${BOOTSTRAP_ADMIN_EMAIL:}") String email,
                          @Value("${BOOTSTRAP_ADMIN_PASSWORD:}") String password) {
        this.users = users;
        this.passwords = passwords;
        this.email = email.trim().toLowerCase(Locale.ROOT);
        this.password = password;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (email.isBlank() && password.isBlank()) {
            return;
        }
        if (users.existsByRole(Role.ADMIN)) {
            logger.info("An administrator already exists; no changes made.");
            return;
        }
        int bytes = password.getBytes(StandardCharsets.UTF_8).length;
        if (!email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+") || password.isBlank()
                || bytes < 16 || bytes > 72) {
            throw new IllegalStateException("Set an admin email and a random password of 16 to 72 bytes.");
        }
        if (users.existsByEmail(email)) {
            throw new IllegalStateException("Choose an unused email for the first administrator.");
        }
        users.save(User.builder()
                .name("Administrator")
                .email(email)
                .password(passwords.encode(password))
                .role(Role.ADMIN)
                .build());
        logger.info("Initial administrator created; remove the bootstrap variables from the host.");
    }
}
