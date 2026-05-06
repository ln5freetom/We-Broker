package com.webroker.service;

import com.webroker.domain.entity.Account;
import com.webroker.domain.entity.Transaction;
import com.webroker.domain.enums.TransactionType;
import com.webroker.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public Transaction createTransaction(
            Account account,
            TransactionType type,
            BigDecimal amount,
            BigDecimal balanceAfter,
            String symbol,
            String description
    ) {
        return createTransaction(account, type, amount, balanceAfter, symbol, null, description);
    }

    public Transaction createTransaction(
            Account account,
            TransactionType type,
            BigDecimal amount,
            BigDecimal balanceAfter,
            String symbol,
            Long orderId,
            String description
    ) {
        Transaction transaction = Transaction.builder()
                .account(account)
                .type(type)
                .amount(amount)
                .balanceAfter(balanceAfter)
                .symbol(symbol)
                .orderId(orderId)
                .description(description)
                .build();

        return transactionRepository.save(transaction);
    }

    public Page<Transaction> getTransactionHistory(Account account, Pageable pageable) {
        return transactionRepository.findByAccountIdOrderByCreatedAtDesc(account.getId(), pageable);
    }
}
