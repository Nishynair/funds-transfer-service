package com.example.funds_transfer_service.dto;

import com.example.funds_transfer_service.entity.Currency;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

@Schema(description = "Request to create a funds transfer")
public record TransferRequest(

        @Schema(
                description = "Source account number",
                example = "ACC-1001"
        )
        @NotBlank(message = "Source account number is required")
        String sourceAccountNumber,

        @Schema(
                description = "Destination account number",
                example = "ACC-2001"
        )
        @NotBlank(message = "Destination account number is required")
        String destinationAccountNumber,

        @Schema(
                description = "Transfer amount. Must be positive.",
                example = "1000000"
        )
        @NotNull(message = "Amount is required")
        @Positive(message = "Amount must be positive")
        BigDecimal amount,

        @Schema(
                description = "Currency of the transfer",
                example = "IDR",
                allowableValues = {"IDR", "USD"}
        )
        @NotNull(message = "Currency is required")
        Currency currency
) {}
