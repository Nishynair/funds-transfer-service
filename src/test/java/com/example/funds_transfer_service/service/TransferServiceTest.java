package com.example.funds_transfer_service.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import com.example.funds_transfer_service.dto.TransferRequest;
import com.example.funds_transfer_service.dto.TransferResponse;
import com.example.funds_transfer_service.entity.Account;
import com.example.funds_transfer_service.entity.AccountType;
import com.example.funds_transfer_service.entity.Currency;
import com.example.funds_transfer_service.entity.Role;
import com.example.funds_transfer_service.entity.Transfer;
import com.example.funds_transfer_service.entity.TransferStatus;
import com.example.funds_transfer_service.entity.User;
import com.example.funds_transfer_service.exception.TransferValidationException;
import com.example.funds_transfer_service.repository.AccountRepository;
import com.example.funds_transfer_service.repository.TransferRepository;
import com.example.funds_transfer_service.repository.UserRepository;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class TransferServiceTest {

    @Mock
    private TransferRepository transferRepository;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TransferService transferService;

    private User user;
    private Account sourceAccount;
    private Account destAccount;

    @BeforeEach
    void setUp() {
        Authentication auth = mock(Authentication.class);
        SecurityContext context = mock(SecurityContext.class);
        when(context.getAuthentication()).thenReturn(auth);
        when(auth.getName()).thenReturn("user1");
        SecurityContextHolder.setContext(context);

        user = User.builder()
                .id(1L)
                .username("user1")
                .role(Role.CUSTOMER)
                .build();

        sourceAccount = Account.builder()
                .id(10L)
                .accountNumber("ACC-1001")
                .owner(user)
                .accountType(AccountType.SAVINGS)
                .currency(Currency.IDR)
                .balance(new BigDecimal("10000000")) // 10,000,000
                .build();

        destAccount = Account.builder()
                .id(11L)
                .accountNumber("ACC-2001")
                .owner(user)
                .accountType(AccountType.SAVINGS)
                .currency(Currency.IDR)
                .balance(new BigDecimal("5000000")) // 5,000,000
                .build();
    }

    @Test
    void createTransfer_successfulTransfer_updatesBalancesAndMarksSuccess() {
        TransferRequest request = new TransferRequest(
                sourceAccount.getAccountNumber(),
                destAccount.getAccountNumber(),
                new BigDecimal("1000000"), // 1,000,000
                Currency.IDR
        );

        when(userRepository.findByUsername("user1")).thenReturn(java.util.Optional.of(user));
        when(accountRepository.findByAccountNumber("ACC-1001")).thenReturn(java.util.Optional.of(sourceAccount));
        when(accountRepository.findByAccountNumber("ACC-2001")).thenReturn(java.util.Optional.of(destAccount));

        // no transfers today
        when(transferRepository.sumTransfersForUserAndDay(
                eq(user),
                eq(Currency.IDR),
                eq(TransferStatus.SUCCESS),
                any(),
                any()
        )).thenReturn(BigDecimal.ZERO);

        when(transferRepository.save(any(Transfer.class))).thenAnswer(invocation -> {
            Transfer t = invocation.getArgument(0);
            if (t.getId() == null) {
                t.setId(1L);
            }
            if (t.getTimestamp() == null) {
                t.setTimestamp(OffsetDateTime.now());
            }
            return t;
        });

        TransferResponse response = transferService.createTransfer(request);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals(TransferStatus.SUCCESS, response.getStatus());
        assertEquals(new BigDecimal("1000000"), response.getAmount());

        // check that they have the right amounts: 9,000,000 and 6,000,000
        assertEquals(new BigDecimal("9000000"), sourceAccount.getBalance());
        assertEquals(new BigDecimal("6000000"), destAccount.getBalance());

        verify(accountRepository, times(1)).save(sourceAccount);
        verify(accountRepository, times(1)).save(destAccount);
        verify(transferRepository, atLeastOnce()).save(any(Transfer.class));
    }

    @Test
    void createTransfer_insufficientBalance_throwsAndMarksFailed() {
        sourceAccount.setBalance(new BigDecimal("500000")); // 500,000

        TransferRequest request = new TransferRequest(
                sourceAccount.getAccountNumber(),
                destAccount.getAccountNumber(),
                new BigDecimal("1000000"), // 1,000,000
                Currency.IDR
        );

        when(userRepository.findByUsername("user1")).thenReturn(java.util.Optional.of(user));
        when(accountRepository.findByAccountNumber("ACC-1001")).thenReturn(java.util.Optional.of(sourceAccount));
        when(accountRepository.findByAccountNumber("ACC-2001")).thenReturn(java.util.Optional.of(destAccount));

        // first pending, then fail
        when(transferRepository.save(any(Transfer.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TransferValidationException ex = assertThrows(
                TransferValidationException.class,
                () -> transferService.createTransfer(request)
        );
        assertEquals(ex.getMessage(), "Source account must have sufficient balance");

        // Source and dest balances should remain same
        assertEquals(new BigDecimal("500000"), sourceAccount.getBalance());
        assertEquals(new BigDecimal("5000000"), destAccount.getBalance());

        // transferRepository.save called at least twice, for PENDING, then FAILED
        verify(transferRepository, atLeast(2)).save(any(Transfer.class));
        verify(accountRepository, never()).save(sourceAccount);
        verify(accountRepository, never()).save(destAccount);
    }

    @Test
    void createTransfer_dailyLimitExceeded_throwsAndMarksFailed() {
        TransferRequest request = new TransferRequest(
                sourceAccount.getAccountNumber(),
                destAccount.getAccountNumber(),
                new BigDecimal("1000000"), // 1,000,000
                Currency.IDR
        );

        when(userRepository.findByUsername("user1")).thenReturn(java.util.Optional.of(user));
        when(accountRepository.findByAccountNumber("ACC-1001")).thenReturn(java.util.Optional.of(sourceAccount));
        when(accountRepository.findByAccountNumber("ACC-2001")).thenReturn(java.util.Optional.of(destAccount));

        // already at limit
        when(transferRepository.sumTransfersForUserAndDay(
                eq(user),
                eq(Currency.IDR),
                eq(TransferStatus.SUCCESS),
                any(),
                any()
        )).thenReturn(new BigDecimal("50000000")); //50,000,000

        when(transferRepository.save(any(Transfer.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TransferValidationException ex = assertThrows(
                TransferValidationException.class,
                () -> transferService.createTransfer(request)
        );
        assertEquals(ex.getMessage(), "Daily transfer limit exceeded");

        // no balance changes
        assertEquals(new BigDecimal("10000000"), sourceAccount.getBalance());
        assertEquals(new BigDecimal("5000000"), destAccount.getBalance());

        verify(transferRepository, atLeast(2)).save(any(Transfer.class)); // PENDING + FAILED
        verify(accountRepository, never()).save(sourceAccount);
        verify(accountRepository, never()).save(destAccount);
    }
}
