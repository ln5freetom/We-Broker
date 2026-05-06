package com.webroker.controller;

import com.webroker.domain.dto.response.TransactionResponse;
import com.webroker.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER')")
@Tag(name = "Transactions", description = "Transaction history endpoints")
public class TransactionController {

    private final AccountService accountService;

    @GetMapping
    @Operation(summary = "Get transaction history paginated")
    public ResponseEntity<Page<TransactionResponse>> getTransactions(Pageable pageable) {
        Page<TransactionResponse> response = accountService.getTransactionHistory(pageable);
        return ResponseEntity.ok(response);
    }
}
