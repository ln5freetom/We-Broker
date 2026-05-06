package com.webroker.service;

import com.webroker.domain.dto.request.DepositWithdrawRequest;
import com.webroker.domain.dto.response.AccountResponse;
import com.webroker.domain.entity.Account;
import com.webroker.domain.entity.User;
import com.webroker.exception.InsufficientFundsException;
import com.webroker.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;
    @Mock
    private UserService userService;
    @Mock
    private TransactionService transactionService;

    private AccountService accountService;
    private User user;
    private Account account;

    @BeforeEach
    void setUp() {
        accountService = new AccountService(accountRepository, null, userService, transactionService);
        user = User.builder().id(1L).username("testuser").build();
        account = Account.builder().id(1L).user(user).cashBalance(BigDecimal.ZERO).build();
    }

    @Test
    void deposit_ShouldIncreaseBalance() {
        DepositWithdrawRequest request = new DepositWithdrawRequest();
        request.setAmount(new BigDecimal("1000.00"));

        when(userService.getCurrentUser()).thenReturn(user);
        when(accountRepository.findByUserId(1L)).thenReturn(Optional.of(account));
        when(accountRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        AccountResponse response = accountService.deposit(request);

        assertEquals(new BigDecimal("1000.00"), response.getCashBalance());
        verify(transactionService).createTransaction(any(), any(), any(), any(), any(), any());
    }

    @Test
    void withdraw_ShouldDecreaseBalance_WhenSufficientFunds() {
        DepositWithdrawRequest request = new DepositWithdrawRequest();
        request.setAmount(new BigDecimal("500.00"));
        account.setCashBalance(new BigDecimal("1000.00"));

        when(userService.getCurrentUser()).thenReturn(user);
        when(accountRepository.findByUserId(1L)).thenReturn(Optional.of(account));
        when(accountRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        AccountResponse response = accountService.withdraw(request);

        assertEquals(new BigDecimal("500.00"), response.getCashBalance());
    }

    @Test
    void withdraw_ShouldThrowException_WhenInsufficientFunds() {
        DepositWithdrawRequest request = new DepositWithdrawRequest();
        request.setAmount(new BigDecimal("1500.00"));
        account.setCashBalance(new BigDecimal("1000.00"));

        when(userService.getCurrentUser()).thenReturn(user);
        when(accountRepository.findByUserId(1L)).thenReturn(Optional.of(account));

        assertThrows(InsufficientFundsException.class, () -> accountService.withdraw(request));
    }
}
