package com.webroker.service;

import com.webroker.domain.dto.request.DepositWithdrawRequest;
import com.webroker.domain.dto.response.AccountResponse;
import com.webroker.domain.dto.response.TransactionResponse;
import com.webroker.domain.entity.Account;
import com.webroker.domain.entity.Transaction;
import com.webroker.domain.entity.User;
import com.webroker.domain.enums.TransactionType;
import com.webroker.exception.InsufficientFundsException;
import com.webroker.exception.ResourceNotFoundException;
import com.webroker.repository.AccountRepository;
import com.webroker.repository.TransactionRepository;
import com.webroker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final UserService userService;
    private final TransactionService transactionService;

    public AccountResponse getCurrentAccount() {
        Account account = getCurrentUserAccount();
        return toAccountResponse(account);
    }

    @Transactional
    public AccountResponse deposit(DepositWithdrawRequest request) {
        Account account = getCurrentUserAccount();

        BigDecimal amount = request.getAmount();
        BigDecimal newBalance = account.getCashBalance().add(amount);
        account.setCashBalance(newBalance);

        transactionService.createTransaction(account, TransactionType.DEPOSIT, amount, newBalance, null, "Deposit funds");
        account = accountRepository.save(account);

        return toAccountResponse(account);
    }

    @Transactional
    public AccountResponse withdraw(DepositWithdrawRequest request) {
        Account account = getCurrentUserAccount();

        BigDecimal amount = request.getAmount();
        BigDecimal currentBalance = account.getCashBalance();

        if (currentBalance.compareTo(amount) < 0) {
            throw new InsufficientFundsException(amount, currentBalance);
        }

        BigDecimal newBalance = currentBalance.subtract(amount);
        account.setCashBalance(newBalance);

        transactionService.createTransaction(account, TransactionType.WITHDRAWAL, amount, newBalance, null, "Withdrawal");
        account = accountRepository.save(account);

        return toAccountResponse(account);
    }

    public Page<TransactionResponse> getTransactionHistory(Pageable pageable) {
        Account account = getCurrentUserAccount();
        return transactionRepository.findByAccountIdOrderByCreatedAtDesc(account.getId(), pageable)
                .map(this::toTransactionResponse);
    }

    public Account getCurrentUserAccount() {
        User user = userService.getCurrentUser();
        return accountRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Account not found for current user"));
    }

    private AccountResponse toAccountResponse(Account account) {
        return new AccountResponse(
                account.getId(),
                account.getUser().getId(),
                account.getCashBalance(),
                account.getStatus(),
                account.getCreatedAt()
        );
    }

    private TransactionResponse toTransactionResponse(Transaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getType(),
                transaction.getAmount(),
                transaction.getBalanceAfter(),
                transaction.getSymbol(),
                transaction.getDescription(),
                transaction.getCreatedAt().atZone(java.time.ZoneOffset.UTC).toInstant()
        );
    }
}
