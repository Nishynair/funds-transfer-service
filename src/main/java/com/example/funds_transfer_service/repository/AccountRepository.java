package com.example.funds_transfer_service.repository;

import com.example.funds_transfer_service.entity.Account;
import com.example.funds_transfer_service.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {

    List<Account> findByOwner(User owner);

    Optional<Account> findByAccountNumber(String accountNumber);
}