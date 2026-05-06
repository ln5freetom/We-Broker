package com.webroker.service;

import com.webroker.domain.dto.response.WatchlistResponse;
import com.webroker.domain.entity.User;
import com.webroker.domain.entity.Watchlist;
import com.webroker.exception.BadRequestException;
import com.webroker.repository.WatchlistRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WatchlistServiceTest {

    @Mock
    private WatchlistRepository watchlistRepository;
    @Mock
    private UserService userService;
    @Mock
    private AlphaVantageService alphaVantageService;

    private WatchlistService watchlistService;
    private User user;
    private Watchlist watchlist;

    @BeforeEach
    void setUp() {
        watchlistService = new WatchlistService(watchlistRepository, userService, alphaVantageService);
        user = User.builder().id(1L).username("testuser").build();
        watchlist = Watchlist.builder().id(1L).user(user).items(new ArrayList<>()).build();
    }

    @Test
    void addToWatchlist_ShouldThrowException_WhenAlreadyExists() {
        when(userService.getCurrentUser()).thenReturn(user);
        when(watchlistRepository.findByUserId(1L)).thenReturn(Optional.of(watchlist));

        // Add first time
        watchlist.getItems().add(com.webroker.domain.entity.WatchlistItem.builder()
                .id(1L).symbol("AAPL").watchlist(watchlist).build());

        assertThrows(BadRequestException.class, () -> watchlistService.addToWatchlist("AAPL"));
    }
}
