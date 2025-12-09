package com.example.funds_transfer_service.dto;

import com.example.funds_transfer_service.entity.AccountType;
import com.example.funds_transfer_service.entity.Currency;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
@Schema(description = "Returns a user's account details")
public class AccountResponse {
    @Schema(
            description = "Account number",
            example = "ACC-1001"
    )
    private String accountNumber;

    @Schema(
            description = "Account type",
            example = "SAVINGS",
            allowableValues = {"SAVINGS", "CURRENT"}
    )
    private AccountType accountType;

    @Schema(
            description = "Account currency",
            example = "IDR",
            allowableValues = {"IDR", "USD"}
    )
    private Currency currency;
    
    @Schema(
            description = "Current balance of the account",
            example = "5000000"
    )
    private BigDecimal balance;
}
