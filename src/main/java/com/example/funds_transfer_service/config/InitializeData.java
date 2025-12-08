package com.example.funds_transfer_service.config;

import java.math.BigDecimal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.funds_transfer_service.entity.Account;
import com.example.funds_transfer_service.entity.AccountType;
import com.example.funds_transfer_service.entity.Currency;
import com.example.funds_transfer_service.entity.Role;
import com.example.funds_transfer_service.entity.User;
import com.example.funds_transfer_service.repository.AccountRepository;
import com.example.funds_transfer_service.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class InitializeData {

    private static final Logger log = LoggerFactory.getLogger(InitializeData.class);

    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner initData() {
        return args -> {
            User user1 = createUserIfNotExists("user1", "password1", Role.CUSTOMER);
            User user2 = createUserIfNotExists("user2", "password2", Role.CUSTOMER);
            User admin1 = createUserIfNotExists("admin1", "adminpassword1", Role.ADMIN);

            createAccountIfNotExists("ACC-1001", user1, AccountType.SAVINGS, Currency.IDR, new BigDecimal("5000000"));
            createAccountIfNotExists("ACC-1002", user1, AccountType.CURRENT, Currency.USD, new BigDecimal("1000"));
            createAccountIfNotExists("ACC-2001", user2, AccountType.SAVINGS, Currency.IDR, new BigDecimal("7500000"));
            createAccountIfNotExists("ACC-3001", admin1, AccountType.SAVINGS, Currency.IDR, new BigDecimal("0"));
        
        };
    }

    private User createUserIfNotExists(String username, String rawPassword, Role role) {
        return userRepository.findByUsername(username).orElseGet(() -> {
            User user = User.builder()
                    .username(username)
                    .password(passwordEncoder.encode(rawPassword))
                    .role(role)
                    .build();
            userRepository.save(user);
            log.info("Created user '{}' with role {}", username, role);
            return user;
        });
    }

    private void createAccountIfNotExists(
            String accountNumber,
            User owner,
            AccountType type,
            Currency currency,
            BigDecimal balance
    ) {
        accountRepository.findByAccountNumber(accountNumber).ifPresentOrElse(
                existing -> log.info("Account '{}' already exists", accountNumber),
                () -> {
                    Account acc = Account.builder()
                            .accountNumber(accountNumber)
                            .owner(owner)
                            .accountType(type)
                            .currency(currency)
                            .balance(balance)
                            .build();
                    accountRepository.save(acc);
                    log.info("Created account '{}' for user '{}'", accountNumber, owner.getUsername());
                }
        );
    }
}
