package com.webroker.domain.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class DepositWithdrawRequest {
    @NotNull
    @DecimalMin("0.01")
    private BigDecimal amount;
}
