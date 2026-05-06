package com.webroker.controller;

import com.webroker.domain.dto.request.DepositWithdrawRequest;
import com.webroker.domain.dto.response.AccountResponse;
import com.webroker.domain.dto.response.TransactionResponse;
import com.webroker.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER')")
@Tag(name = "Account", description = "Account management endpoints")
public class AccountController {

    private final AccountService accountService;

    @GetMapping
    @Operation(summary = "Get current user account information")
    public ResponseEntity<AccountResponse> getAccount() {
        AccountResponse response = accountService.getCurrentAccount();
        return ResponseEntity.ok(response);
    }

    @PostMapping("/deposit")
    @Operation(summary = "Deposit funds into account")
    public ResponseEntity<AccountResponse> deposit(@Valid @RequestBody DepositWithdrawRequest request) {
        AccountResponse response = accountService.deposit(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/withdraw")
    @Operation(summary = "Withdraw funds from account")
    public ResponseEntity<AccountResponse> withdraw(@Valid @RequestBody DepositWithdrawRequest request) {
        AccountResponse response = accountService.withdraw(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/transactions")
    @Operation(summary = "Get transaction history paginated")
    public ResponseEntity<Page<TransactionResponse>> getTransactions(Pageable pageable) {
        Page<TransactionResponse> response = accountService.getTransactionHistory(pageable);
        return ResponseEntity.ok(response);
    }
}
