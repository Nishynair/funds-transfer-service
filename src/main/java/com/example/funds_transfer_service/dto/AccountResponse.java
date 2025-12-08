package com.example.funds_transfer_service.dto;

import com.example.funds_transfer_service.entity.AccountType;
import com.example.funds_transfer_service.entity.Currency;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class AccountResponse {
    private String accountNumber;
    private AccountType accountType;
    private Currency currency;
    private BigDecimal balance;
}
