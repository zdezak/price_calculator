package com.zdezak.price_calculator.config;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.zdezak.price_calculator.domain.Role;
import com.zdezak.price_calculator.domain.entity.User;
import com.zdezak.price_calculator.repository.UserRepository;

@Component
public class AdminInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminUsername;
    private final String adminPassword;

    public AdminInitializer(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.password:}") String adminPassword,
            @Value("${app.admin.username:admin}") String adminUsername) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminPassword = adminPassword;
        this.adminUsername = adminUsername;
    }

    @Override
    public void run(String... args) throws Exception {
        log.info("Admin init: username={}, passwordIsBlank={}", adminUsername, adminPassword.isBlank());
        if (userRepository.findByUsername(adminUsername).isPresent()) {
            return;
        }
        String password = adminPassword;
        if (password.isBlank()) {
            password =  generatePassword();
            log.warn("=====================================================");
            log.warn("Сгенерирован пароль администратора: {}", password);
            log.warn("Сохраните его! Он больше не будет показан.");
            log.warn("=====================================================");
        }
        User admin = new User();
        admin.setUsername(adminUsername);
        admin.setPassword(passwordEncoder.encode(password));
        admin.setRoles(Set.of(Role.ROLE_ADMIN));
        userRepository.save(admin);
        log.info("Создан первый администратор '{}'", adminUsername);
    }

    private String generatePassword() {
        byte[] bytes= new byte[16];
        new SecureRandom().nextBytes(bytes);;
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

}
