package com.example.funds_transfer_service.service;

import com.example.funds_transfer_service.dto.PageResponse;
import com.example.funds_transfer_service.dto.TransferRequest;
import com.example.funds_transfer_service.dto.TransferResponse;
import com.example.funds_transfer_service.entity.*;
import com.example.funds_transfer_service.exception.ResourceNotFoundException;
import com.example.funds_transfer_service.exception.TransferValidationException;
import com.example.funds_transfer_service.repository.AccountRepository;
import com.example.funds_transfer_service.repository.TransferRepository;
import com.example.funds_transfer_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Service
@RequiredArgsConstructor
public class TransferService {

    // limit based on spec doc, 50,000,000 IDR 
    private static final BigDecimal DAILY_LIMIT_IDR = new BigDecimal("50000000");

    private final TransferRepository transferRepository;
    private final AccountRepository accountRepository;
    private final UserRepository userRepository;

    // dont roll back for TransferValidationException cos we want to log failed attempts
    @Transactional(noRollbackFor = TransferValidationException.class)
    public TransferResponse createTransfer(TransferRequest request) {

        String currentUsername = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        // get user, source account and destination account
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Account source = accountRepository.findByAccountNumber(request.sourceAccountNumber())
                .orElseThrow(() -> new ResourceNotFoundException("Source account not found"));

        Account destination = accountRepository.findByAccountNumber(request.destinationAccountNumber())
                .orElseThrow(() -> new ResourceNotFoundException("Destination account not found"));

        // log pending transfer before validation
        Transfer transfer = new Transfer();
        transfer.setSourceAccount(source.getAccountNumber());
        transfer.setDestinationAccount(destination.getAccountNumber());
        transfer.setAmount(request.amount());
        transfer.setCurrency(request.currency());
        transfer.setStatus(TransferStatus.PENDING);
        transfer.setTimestamp(OffsetDateTime.now(ZoneOffset.UTC));
        transfer.setInitiatedBy(currentUser);

        transfer = transferRepository.save(transfer);

        try {
            // customer can only transfer from their own accounts
            boolean isCustomer = currentUser.getRole().equals(Role.CUSTOMER);
            boolean isUserSourceOwner = (source.getOwner().getId().equals(currentUser.getId()));
            if ( isCustomer && !isUserSourceOwner ) {
                throw new TransferValidationException("Transfer from this account not allowed");
            }

            // validate the conditions of transfer, throw exception if any rule is invalidated
            validateTransferLogic(request, source, destination, currentUser);

            // update balance for source and destination accounts
            source.setBalance(source.getBalance().subtract(request.amount()));
            destination.setBalance(destination.getBalance().add(request.amount()));
            accountRepository.save(source);
            accountRepository.save(destination);

            // set transfer as SUCCESS
            transfer.setStatus(TransferStatus.SUCCESS);
            Transfer saved = transferRepository.save(transfer);
            
            return toResponse(saved);

        } catch (TransferValidationException ex) {
            // mark transfer as FAILED and save
            transfer.setStatus(TransferStatus.FAILED);
            transferRepository.save(transfer);

            // throw exception after saving failed state
            throw ex;
        }
    }

    public PageResponse<TransferResponse> getTransfersForAccount(
            String accountNumber,
            int page,
            int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "timestamp"));

        Page<Transfer> transferPage =
                transferRepository.findBySourceAccountOrDestinationAccount(
                        accountNumber, accountNumber, pageable);

        return PageResponse.<TransferResponse>builder()
                .page(transferPage.getNumber())
                .size(transferPage.getSize())
                .totalElements(transferPage.getTotalElements())
                .totalPages(transferPage.getTotalPages())
                .last(transferPage.isLast())
                .content(
                        transferPage.getContent().stream()
                                .map(this::toResponse)
                                .toList()
                )
                .build();
    }

    private void validateTransferLogic(
            TransferRequest request,
            Account source,
            Account destination,
            User currentUser
    ) {
        // Cannot transfer to same account
        if (source.getAccountNumber().equals(destination.getAccountNumber())) {
            throw new TransferValidationException("Source and destination accounts cannot be the same");
        }

        // Both accounts must have same currency, for ease of this project
        if (source.getCurrency() != request.currency() ||
                destination.getCurrency() != request.currency()) {
            throw new TransferValidationException("Source and destination accounts must have same currency");
        }

        // Source account must have sufficient balance
        if (source.getBalance().compareTo(request.amount()) < 0) {
            throw new TransferValidationException("Source account must have sufficient balance");
        }

        // Daily limit (applies to IDR per requirements)
        if (request.currency().equals(Currency.IDR)) {
            checkDailyLimit(currentUser, request.amount(), request.currency());
        }
    }

    private void checkDailyLimit(User user, BigDecimal amount, Currency currency) {
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        OffsetDateTime startOfDay = today.atStartOfDay().atOffset(ZoneOffset.UTC);
        OffsetDateTime endOfDay = today.plusDays(1).atStartOfDay().atOffset(ZoneOffset.UTC);

        // only sum up the successful transfers
        BigDecimal todaySum =
                transferRepository.sumTransfersForUserAndDay(
                        user,
                        currency,
                        TransferStatus.SUCCESS,
                        startOfDay,
                        endOfDay
                );

        BigDecimal newTotal = todaySum.add(amount);
        if (newTotal.compareTo(DAILY_LIMIT_IDR) > 0) {
            throw new TransferValidationException("Daily transfer limit exceeded");
        }
    }

    private TransferResponse toResponse(Transfer transfer) {
        return TransferResponse.builder()
                .id(transfer.getId())
                .sourceAccount(transfer.getSourceAccount())
                .destinationAccount(transfer.getDestinationAccount())
                .amount(transfer.getAmount())
                .currency(transfer.getCurrency())
                .status(transfer.getStatus())
                .timestamp(transfer.getTimestamp())
                .build();
    }
}
