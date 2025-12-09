package com.example.funds_transfer_service.controller;


import com.example.funds_transfer_service.dto.PageResponse;
import com.example.funds_transfer_service.dto.TransferRequest;
import com.example.funds_transfer_service.dto.TransferResponse;
import com.example.funds_transfer_service.service.TransferService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/transfers")
@RequiredArgsConstructor
@Tag(name = "Transfers", description = "Funds transfer and transaction history APIs")
public class TransferController {

    private final TransferService transferService;

    @Operation(
            summary = "Create a funds transfer",
            description = """
                    Initiates a funds transfer from one account to another.
                    Applies the following rules:
                    - Cannot transfer to the same account.
                    - Must have sufficient balance.
                    - Subject to daily transfer limits per user.
                    """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Transfer created and processed"),
            @ApiResponse(responseCode = "400", description = "Validation or business rule failure"),
            @ApiResponse(responseCode = "401", description = "Unauthorized – missing or invalid JWT"),
            @ApiResponse(responseCode = "403", description = "Forbidden – authenticated but not allowed"),
            @ApiResponse(responseCode = "404", description = "Source or destination account not found")
    })
    @PostMapping
    public ResponseEntity<TransferResponse> createTransfer(
            @RequestBody TransferRequest request) {
        return ResponseEntity.ok(transferService.createTransfer(request));
    }

    @Operation(
            summary = "Get transaction history for an account",
            description = """
                    Returns a paginated list of transfers associated with a given account.
                    The account number must belong to the authenticated user (unless the caller is ADMIN).
                    """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Transactions retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid query parameters"),
            @ApiResponse(responseCode = "401", description = "Unauthorized – missing or invalid JWT"),
            @ApiResponse(responseCode = "403", description = "Forbidden – authenticated but not allowed"),
            @ApiResponse(responseCode = "404", description = "Account not found")
    })
    @GetMapping
    public ResponseEntity<PageResponse<TransferResponse>> getTransfers(
            @RequestParam("account") String accountNumber,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(
                transferService.getTransfersForAccount(accountNumber, page, size));
    }
}
