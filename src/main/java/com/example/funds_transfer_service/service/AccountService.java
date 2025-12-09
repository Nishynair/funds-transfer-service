package com.example.funds_transfer_service.service;

import com.example.funds_transfer_service.dto.AccountResponse;
import com.example.funds_transfer_service.entity.Account;
import com.example.funds_transfer_service.entity.User;
import com.example.funds_transfer_service.exception.ResourceNotFoundException;
import com.example.funds_transfer_service.repository.AccountRepository;
import com.example.funds_transfer_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import com.example.funds_transfer_service.entity.Role;
import com.example.funds_transfer_service.exception.UnauthorizedException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;

    public List<AccountResponse> getAccountsForUser(Long userId) {
        User requestedUser = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Requested user not found"));

        String currentUsername = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Current user not found"));

        Role currentUserRole = currentUser.getRole();

        if(currentUserRole.equals(Role.CUSTOMER)){
            // Customers can only request their own data
            if (!currentUser.getId().equals(requestedUser.getId())) {
                throw new UnauthorizedException("Access denied");
            }
        }
        // Admins can access any account, technically there should only be 2 roles Customer & Admin but just a sanity check
        else if (currentUserRole != Role.ADMIN){
            throw new UnauthorizedException("Access denied");
        }

        List<Account> accounts = accountRepository.findByOwner(requestedUser);
        return accounts.stream()
                .map(a -> AccountResponse.builder()
                        .accountNumber(a.getAccountNumber())
                        .accountType(a.getAccountType())
                        .currency(a.getCurrency())
                        .balance(a.getBalance())
                        .build())
                .toList();
    }
}
