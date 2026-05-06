package com.webroker.controller;

import com.webroker.domain.dto.response.StockQuoteResponse;
import com.webroker.domain.dto.response.WatchlistResponse;
import com.webroker.service.WatchlistService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/watchlist")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER')")
@Tag(name = "Watchlist", description = "Watchlist management endpoints")
public class WatchlistController {

    private final WatchlistService watchlistService;

    @GetMapping
    @Operation(summary = "Get current user watchlist")
    public ResponseEntity<WatchlistResponse> getWatchlist() {
        WatchlistResponse response = watchlistService.getWatchlist();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/quotes")
    @Operation(summary = "Get watchlist with current stock quotes")
    public ResponseEntity<List<StockQuoteResponse>> getWatchlistWithQuotes() {
        List<StockQuoteResponse> response = watchlistService.getWatchlistWithQuotes();
        return ResponseEntity.ok(response);
    }

    @PostMapping
    @Operation(summary = "Add stock to watchlist")
    public ResponseEntity<WatchlistResponse> addToWatchlist(@RequestParam String symbol) {
        WatchlistResponse response = watchlistService.addToWatchlist(symbol);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{itemId}")
    @Operation(summary = "Remove stock from watchlist")
    public ResponseEntity<Void> removeFromWatchlist(@PathVariable Long itemId) {
        watchlistService.removeFromWatchlist(itemId);
        return ResponseEntity.noContent().build();
    }
}
