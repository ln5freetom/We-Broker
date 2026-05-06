package com.webroker.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.math.BigDecimal;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InsufficientSharesException extends RuntimeException {
    private final BigDecimal required;
    private final BigDecimal available;

    public InsufficientSharesException(BigDecimal required, BigDecimal available) {
        super(String.format("Insufficient shares: required %s, available %s", required, available));
        this.required = required;
        this.available = available;
    }

    public BigDecimal getRequired() {
        return required;
    }

    public BigDecimal getAvailable() {
        return available;
    }
}
