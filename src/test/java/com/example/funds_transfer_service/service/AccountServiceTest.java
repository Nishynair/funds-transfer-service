package com.example.funds_transfer_service.service;

import com.example.funds_transfer_service.dto.AccountResponse;
import com.example.funds_transfer_service.entity.Account;
import com.example.funds_transfer_service.entity.AccountType;
import com.example.funds_transfer_service.entity.Currency;
import com.example.funds_transfer_service.entity.Role;
import com.example.funds_transfer_service.entity.User;
import com.example.funds_transfer_service.exception.UnauthorizedException;
import com.example.funds_transfer_service.repository.AccountRepository;
import com.example.funds_transfer_service.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AccountService accountService;

    private User currentUser;
    private User otherUser;

    @BeforeEach
    void setUp() {
        // Mock SecurityContext for "user1"
        Authentication auth = mock(Authentication.class);
        SecurityContext context = mock(SecurityContext.class);
        when(context.getAuthentication()).thenReturn(auth);
        when(auth.getName()).thenReturn("user1");
        SecurityContextHolder.setContext(context);

        currentUser = User.builder()
                .id(1L)
                .username("user1")
                .role(Role.CUSTOMER)
                .build();

        otherUser = User.builder()
                .id(2L)
                .username("user2")
                .role(Role.CUSTOMER)
                .build();
    }

    @Test
    void getAccountsForUser_customerCanViewOwnAccounts() {

        Account acc = Account.builder()
                .id(10L)
                .accountNumber("ACC-1001")
                .accountType(AccountType.SAVINGS)
                .currency(Currency.IDR)
                .balance(new BigDecimal("5000000"))
                .owner(currentUser)
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(currentUser));
        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(currentUser));
        when(accountRepository.findByOwner(currentUser)).thenReturn(List.of(acc));

        List<AccountResponse> responses = accountService.getAccountsForUser(1L);

        assertEquals(1, responses.size());
        AccountResponse resp = responses.get(0);
        assertEquals("ACC-1001", resp.getAccountNumber());
        assertEquals(new BigDecimal("5000000"), resp.getBalance());
    }

    @Test
    void getAccountsForUser_customerCannotViewOthersAccounts() {
        when(userRepository.findById(2L)).thenReturn(Optional.of(otherUser));
        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(currentUser));

        assertThrows(
                UnauthorizedException.class,
                () -> accountService.getAccountsForUser(2L)
        );

        verify(accountRepository, never()).findByOwner(any());
    }
}
