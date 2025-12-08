package com.example.funds_transfer_service.config;

import com.example.funds_transfer_service.entity.Role;
import com.example.funds_transfer_service.entity.User;
import com.example.funds_transfer_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class InitializeUsers {

    private static final Logger log = LoggerFactory.getLogger(InitializeUsers.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner initData() {
        return args -> {
            createUserIfNotExists("user1", "password1", Role.CUSTOMER);
            createUserIfNotExists("user2", "password2", Role.CUSTOMER);
            createUserIfNotExists("admin1", "adminpassword1", Role.ADMIN);
        };
    }

    private void createUserIfNotExists(String username, String rawPassword, Role role) {
        userRepository.findByUsername(username).ifPresentOrElse(
                existing -> log.info("User already exists"),
                () -> {
                    User user = User.builder()
                            .username(username)
                            .password(passwordEncoder.encode(rawPassword))
                            .role(role)
                            .build();
                    userRepository.save(user);
                    log.info("Created user '{}' with role {}", username, role);
                }
        );
    }
}
