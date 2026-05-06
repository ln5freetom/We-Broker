package com.webroker.domain.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PortfolioResponse {
    private Long id;
    private Long userId;
    private List<HoldingResponse> holdings;
    private BigDecimal totalCost;
    private BigDecimal currentValue;
    private BigDecimal totalGainLoss;
    private BigDecimal gainLossPercent;
    private LocalDateTime createdAt;
}
