package com.webroker.domain.dto.request;

import com.webroker.domain.enums.OrderType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OrderRequest {
    @NotBlank
    private String symbol;

    @NotNull
    private OrderType type;

    @NotNull
    @Min(1)
    private Integer quantity;
}
