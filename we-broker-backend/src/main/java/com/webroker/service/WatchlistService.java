package com.webroker.service;

import com.webroker.domain.dto.response.StockQuoteResponse;
import com.webroker.domain.dto.response.WatchlistItemResponse;
import com.webroker.domain.dto.response.WatchlistResponse;
import com.webroker.domain.entity.User;
import com.webroker.domain.entity.Watchlist;
import com.webroker.domain.entity.WatchlistItem;
import com.webroker.exception.BadRequestException;
import com.webroker.exception.ResourceNotFoundException;
import com.webroker.repository.WatchlistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WatchlistService {

    private final WatchlistRepository watchlistRepository;
    private final UserService userService;
    private final AlphaVantageService alphaVantageService;

    public WatchlistResponse getWatchlist() {
        Watchlist watchlist = getCurrentUserWatchlist();
        List<WatchlistItemResponse> items = watchlist.getItems().stream()
                .map(this::toItemResponse)
                .collect(Collectors.toList());
        return new WatchlistResponse(watchlist.getId(), items);
    }

    public List<StockQuoteResponse> getWatchlistWithQuotes() {
        Watchlist watchlist = getCurrentUserWatchlist();
        return watchlist.getItems().stream()
                .map(item -> {
                    try {
                        return alphaVantageService.getQuote(item.getSymbol());
                    } catch (Exception e) {
                        return new StockQuoteResponse(item.getSymbol(), null, null, null, null, null, null, null, null);
                    }
                })
                .collect(Collectors.toList());
    }

    @Transactional
    public WatchlistResponse addToWatchlist(String symbol) {
        Watchlist watchlist = getCurrentUserWatchlist();

        boolean alreadyExists = watchlist.getItems().stream()
                .anyMatch(item -> item.getSymbol().equalsIgnoreCase(symbol));
        if (alreadyExists) {
            throw new BadRequestException("Symbol " + symbol + " is already in watchlist");
        }

        // Verify symbol exists by getting a quote
        try {
            alphaVantageService.getQuote(symbol);
        } catch (Exception e) {
            throw new BadRequestException("Invalid symbol: " + symbol);
        }

        WatchlistItem item = WatchlistItem.builder()
                .watchlist(watchlist)
                .symbol(symbol.toUpperCase())
                .build();
        watchlist.getItems().add(item);

        watchlist = watchlistRepository.save(watchlist);

        return toWatchlistResponse(watchlist);
    }

    @Transactional
    public void removeFromWatchlist(Long itemId) {
        Watchlist watchlist = getCurrentUserWatchlist();
        WatchlistItem item = watchlist.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Watchlist item not found with id: " + itemId));

        watchlist.getItems().remove(item);
        watchlistRepository.save(watchlist);
    }

    private Watchlist getCurrentUserWatchlist() {
        User user = userService.getCurrentUser();
        return watchlistRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Watchlist not found for current user"));
    }

    private WatchlistResponse toWatchlistResponse(Watchlist watchlist) {
        List<WatchlistItemResponse> items = watchlist.getItems().stream()
                .map(this::toItemResponse)
                .collect(Collectors.toList());
        return new WatchlistResponse(watchlist.getId(), items);
    }

    private WatchlistItemResponse toItemResponse(WatchlistItem item) {
        return new WatchlistItemResponse(
                item.getId(),
                item.getSymbol(),
                item.getAddedAt() != null ? item.getAddedAt().atZone(java.time.ZoneOffset.UTC).toInstant() : null
        );
    }
}
