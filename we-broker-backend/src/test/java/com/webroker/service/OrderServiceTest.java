package com.webroker.service;

import com.webroker.domain.dto.request.OrderRequest;
import com.webroker.domain.dto.response.OrderResponse;
import com.webroker.domain.entity.Account;
import com.webroker.domain.entity.Portfolio;
import com.webroker.domain.entity.User;
import com.webroker.domain.enums.OrderType;
import com.webroker.exception.InsufficientFundsException;
import com.webroker.exception.InsufficientSharesException;
import com.webroker.repository.OrderRepository;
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
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private UserService userService;
    @Mock
    private AccountService accountService;
    @Mock
    private PortfolioService portfolioService;
    @Mock
    private TransactionService transactionService;
    @Mock
    private AlphaVantageService alphaVantageService;

    private OrderService orderService;

    private User user;
    private Account account;
    private Portfolio portfolio;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(orderRepository, userService, accountService,
                portfolioService, transactionService, alphaVantageService);

        user = User.builder().id(1L).username("testuser").email("test@example.com").build();
        account = Account.builder().id(1L).user(user).cashBalance(new BigDecimal("1000.00")).build();
        portfolio = Portfolio.builder().id(1L).user(user).build();
    }

    @Test
    void placeBuyOrder_ShouldSucceed_WhenSufficientFunds() {
        OrderRequest request = new OrderRequest();
        request.setSymbol("AAPL");
        request.setType(OrderType.BUY);
        request.setQuantity(10);

        when(userService.getCurrentUser()).thenReturn(user);
        when(accountService.getCurrentUserAccount()).thenReturn(account);
        when(portfolioService.getCurrentUserPortfolio()).thenReturn(portfolio);
        when(alphaVantageService.getPrice("AAPL")).thenReturn(new BigDecimal("150.00"));

        BigDecimal totalAmount = new BigDecimal("1500.00"); // 10 * 150
        account.setCashBalance(new BigDecimal("2000.00"));

        OrderResponse response = orderService.placeOrder(request);

        assertNotNull(response);
        assertEquals("AAPL", response.getSymbol());
        assertEquals(OrderType.BUY, response.getType());
        verify(portfolioService).updateHoldingAfterBuy(any(), any(), anyInt(), any());
    }

    @Test
    void placeBuyOrder_ShouldThrowException_WhenInsufficientFunds() {
        OrderRequest request = new OrderRequest();
        request.setSymbol("AAPL");
        request.setType(OrderType.BUY);
        request.setQuantity(10);

        when(userService.getCurrentUser()).thenReturn(user);
        when(accountService.getCurrentUserAccount()).thenReturn(account);
        when(portfolioService.getCurrentUserPortfolio()).thenReturn(portfolio);
        when(alphaVantageService.getPrice("AAPL")).thenReturn(new BigDecimal("150.00"));

        // Account has 1000, need 1500
        assertThrows(InsufficientFundsException.class, () -> orderService.placeOrder(request));
    }

    @Test
    void placeSellOrder_ShouldThrowException_WhenInsufficientShares() {
        OrderRequest request = new OrderRequest();
        request.setSymbol("AAPL");
        request.setType(OrderType.SELL);
        request.setQuantity(10);

        when(userService.getCurrentUser()).thenReturn(user);
        when(accountService.getCurrentUserAccount()).thenReturn(account);
        when(portfolioService.getCurrentUserPortfolio()).thenReturn(portfolio);
        when(alphaVantageService.getPrice("AAPL")).thenReturn(new BigDecimal("150.00"));
        when(portfolioService.updateHoldingAfterSell(any(), any(), anyInt(), any())).thenReturn(false);

        assertThrows(InsufficientSharesException.class, () -> orderService.placeOrder(request));
    }
}
