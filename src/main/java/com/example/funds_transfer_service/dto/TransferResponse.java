package com.example.funds_transfer_service.dto;

import com.example.funds_transfer_service.entity.Currency;
import com.example.funds_transfer_service.entity.TransferStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Value
@Builder
@Schema(description = "Details of a transfer transaction")
public class TransferResponse {

    @Schema(description = "Transfer ID", example = "101")
    Long id;

    @Schema(description = "Source account number", example = "ACC-1001")
    String sourceAccount;

    @Schema(description = "Destination account number", example = "ACC-2001")
    String destinationAccount;

    @Schema(description = "Transfer amount", example = "1000000")
    BigDecimal amount;

    @Schema(description = "Currency of the transfer amount", example = "IDR")
    Currency currency;

    @Schema(
            description = "Transfer status",
            example = "SUCCESS",
            allowableValues = {"PENDING", "SUCCESS", "FAILED"}
    )
    TransferStatus status;

    @Schema(description = "Time of the transfer (UTC)", example = "2025-12-07T10:23:56Z")
    OffsetDateTime timestamp;
}
