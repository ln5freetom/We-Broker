package com.webroker.service;

import com.webroker.domain.dto.request.OrderRequest;
import com.webroker.domain.dto.response.OrderResponse;
import com.webroker.domain.entity.Account;
import com.webroker.domain.entity.Order;
import com.webroker.domain.entity.Portfolio;
import com.webroker.domain.entity.User;
import com.webroker.domain.enums.OrderStatus;
import com.webroker.domain.enums.OrderType;
import com.webroker.domain.enums.TransactionType;
import com.webroker.exception.InsufficientFundsException;
import com.webroker.exception.InsufficientSharesException;
import com.webroker.exception.ResourceNotFoundException;
import com.webroker.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserService userService;
    private final AccountService accountService;
    private final PortfolioService portfolioService;
    private final TransactionService transactionService;
    private final AlphaVantageService alphaVantageService;

    @Transactional
    public OrderResponse placeOrder(OrderRequest request) {
        User user = userService.getCurrentUser();
        Account account = accountService.getCurrentUserAccount();
        Portfolio portfolio = portfolioService.getCurrentUserPortfolio();

        // Get current market price
        BigDecimal currentPrice = alphaVantageService.getPrice(request.getSymbol());
        BigDecimal totalAmount = currentPrice.multiply(BigDecimal.valueOf(request.getQuantity()));

        // Create order in PENDING status
        Order order = Order.builder()
                .user(user)
                .account(account)
                .symbol(request.getSymbol().toUpperCase())
                .type(request.getType())
                .status(OrderStatus.PENDING)
                .quantity(request.getQuantity())
                .price(currentPrice)
                .totalAmount(totalAmount)
                .build();

        order = orderRepository.save(order);

        try {
            // Process based on order type
            if (request.getType() == OrderType.BUY) {
                processBuyOrder(order, account, portfolio, totalAmount);
            } else if (request.getType() == OrderType.SELL) {
                processSellOrder(order, account, portfolio, totalAmount);
            }

            // Mark order as FILLED
            order.setStatus(OrderStatus.FILLED);
            order.setFilledAt(LocalDateTime.now());

            // Create transaction
            TransactionType transactionType = request.getType() == OrderType.BUY
                    ? TransactionType.BUY
                    : TransactionType.SELL;
            transactionService.createTransaction(
                    account,
                    transactionType,
                    totalAmount,
                    account.getCashBalance(),
                    request.getSymbol().toUpperCase(),
                    order.getId(),
                    String.format("%s %d shares of %s at $%.2f",
                            request.getType(), request.getQuantity(), request.getSymbol(), currentPrice)
            );

        } catch (Exception e) {
            order.setStatus(OrderStatus.REJECTED);
            order.setRejectionReason(e.getMessage());
        }

        order = orderRepository.save(order);
        return toOrderResponse(order);
    }

    private void processBuyOrder(Order order, Account account, Portfolio portfolio, BigDecimal totalAmount) {
        // Check sufficient funds
        if (account.getCashBalance().compareTo(totalAmount) < 0) {
            throw new InsufficientFundsException(totalAmount, account.getCashBalance());
        }

        // Deduct cash
        account.setCashBalance(account.getCashBalance().subtract(totalAmount));

        // Add to portfolio
        portfolioService.updateHoldingAfterBuy(
                portfolio,
                order.getSymbol(),
                order.getQuantity(),
                order.getPrice()
        );
    }

    private void processSellOrder(Order order, Account account, Portfolio portfolio, BigDecimal totalAmount) {
        // Check sufficient shares
        boolean success = portfolioService.updateHoldingAfterSell(
                portfolio,
                order.getSymbol(),
                order.getQuantity(),
                order.getPrice()
        );

        if (!success) {
            throw new InsufficientSharesException(BigDecimal.valueOf(order.getQuantity()),
                    getAvailableShares(portfolio, order.getSymbol()));
        }

        // Add cash
        account.setCashBalance(account.getCashBalance().add(totalAmount));
    }

    private BigDecimal getAvailableShares(Portfolio portfolio, String symbol) {
        var holding = portfolioService.getHoldingBySymbol(portfolio, symbol);
        return holding != null ? BigDecimal.valueOf(holding.getQuantity()) : BigDecimal.ZERO;
    }

    public OrderResponse getOrderById(Long orderId) {
        User user = userService.getCurrentUser();
        Order order = orderRepository.findByIdAndUserId(orderId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));
        return toOrderResponse(order);
    }

    public Page<OrderResponse> getOrderHistory(Pageable pageable) {
        User user = userService.getCurrentUser();
        return orderRepository.findByUserIdOrderByCreatedAtDesc(user.getId(), pageable)
                .map(this::toOrderResponse);
    }

    @Transactional
    public void cancelOrder(Long orderId) {
        User user = userService.getCurrentUser();
        Order order = orderRepository.findByIdAndUserId(orderId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new IllegalStateException("Only pending orders can be canceled");
        }

        order.setStatus(OrderStatus.REJECTED);
        order.setRejectionReason("Canceled by user");
        orderRepository.save(order);
    }

    private OrderResponse toOrderResponse(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getUser().getId(),
                order.getSymbol(),
                order.getType(),
                order.getStatus(),
                BigDecimal.valueOf(order.getQuantity()),
                order.getPrice(),
                order.getTotalAmount(),
                order.getFilledAt() != null ? order.getFilledAt().atZone(java.time.ZoneOffset.UTC).toInstant() : null,
                order.getCreatedAt().atZone(java.time.ZoneOffset.UTC).toInstant()
        );
    }
}
