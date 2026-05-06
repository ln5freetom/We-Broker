package com.webroker.controller;

import com.webroker.domain.dto.response.StockQuoteResponse;
import com.webroker.service.AlphaVantageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/market")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER')")
@Tag(name = "Market Data", description = "Market data and stock search endpoints")
public class MarketDataController {

    private final AlphaVantageService alphaVantageService;

    @GetMapping("/quote/{symbol}")
    @Operation(summary = "Get current stock quote by symbol")
    public ResponseEntity<StockQuoteResponse> getQuote(@PathVariable String symbol) {
        StockQuoteResponse response = alphaVantageService.getQuote(symbol);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    @Operation(summary = "Search for stocks by keyword")
    public ResponseEntity<List<StockQuoteResponse>> searchStocks(@RequestParam String keyword) {
        List<StockQuoteResponse> response = alphaVantageService.searchStocks(keyword);
        return ResponseEntity.ok(response);
    }
}
