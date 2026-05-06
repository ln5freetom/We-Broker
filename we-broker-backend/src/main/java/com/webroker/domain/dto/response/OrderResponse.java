package com.webroker.domain.dto.response;

import com.webroker.domain.enums.OrderStatus;
import com.webroker.domain.enums.OrderType;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@AllArgsConstructor
public class OrderResponse {
    private Long id;
    private Long userId;
    private String symbol;
    private OrderType type;
    private OrderStatus status;
    private BigDecimal quantity;
    private BigDecimal price;
    private BigDecimal totalAmount;
    private Instant filledAt;
    private Instant createdAt;
}
