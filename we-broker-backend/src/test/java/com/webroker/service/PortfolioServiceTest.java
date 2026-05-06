package com.webroker.service;

import com.webroker.domain.dto.response.PortfolioResponse;
import com.webroker.domain.entity.Portfolio;
import com.webroker.domain.entity.User;
import com.webroker.repository.PortfolioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PortfolioServiceTest {

    @Mock
    private PortfolioRepository portfolioRepository;
    @Mock
    private UserService userService;
    @Mock
    private AlphaVantageService alphaVantageService;

    private PortfolioService portfolioService;
    private User user;
    private Portfolio portfolio;

    @BeforeEach
    void setUp() {
        portfolioService = new PortfolioService(portfolioRepository, null, userService, alphaVantageService);
        user = User.builder().id(1L).username("testuser").build();
        portfolio = Portfolio.builder().id(1L).user(user).holdings(new ArrayList<>()).build();
    }

    @Test
    void getPortfolioWithSummary_ShouldReturnEmptyPortfolio_WhenNoHoldings() {
        when(userService.getCurrentUser()).thenReturn(user);
        when(portfolioRepository.findByUserId(1L)).thenReturn(Optional.of(portfolio));

        PortfolioResponse response = portfolioService.getPortfolioWithSummary();

        assertNotNull(response);
        assertEquals(0, response.getHoldings().size());
        assertEquals(BigDecimal.ZERO, response.getTotalCost());
        assertEquals(BigDecimal.ZERO, response.getCurrentValue());
    }
}
