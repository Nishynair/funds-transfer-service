package com.example.funds_transfer_service.controller;

import com.example.funds_transfer_service.dto.AccountResponse;
import com.example.funds_transfer_service.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/accounts")
@RequiredArgsConstructor
@Tag(name = "Accounts", description = "Account management APIs")
public class AccountController {

    private final AccountService accountService;

    @Operation(
            summary = "Get accounts for a user",
            description = """
                    Returns one or more accounts belonging to the requested user.
                    - CUSTOMER: can only retrieve their own accounts.
                    - ADMIN: can retrieve accounts for any user.
                    """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Accounts retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized: Missing or invalid JWT"),
            @ApiResponse(responseCode = "403", description = "Forbidden: Authenticated, but not allowed"),
            @ApiResponse(responseCode = "404", description = "Not found")
    })
    @GetMapping("/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")

    public ResponseEntity<List<AccountResponse>> getAccounts(@PathVariable Long userId) {
        List<AccountResponse> accounts = accountService.getAccountsForUser(userId);
        return ResponseEntity.ok(accounts);
    }
}
