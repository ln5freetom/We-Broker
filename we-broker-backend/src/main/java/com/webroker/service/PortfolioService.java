package com.webroker.service;

import com.webroker.domain.dto.response.HoldingResponse;
import com.webroker.domain.dto.response.PortfolioResponse;
import com.webroker.domain.entity.Holding;
import com.webroker.domain.entity.Portfolio;
import com.webroker.domain.entity.User;
import com.webroker.exception.ResourceNotFoundException;
import com.webroker.repository.HoldingRepository;
import com.webroker.repository.PortfolioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PortfolioService {

    private final PortfolioRepository portfolioRepository;
    private final HoldingRepository holdingRepository;
    private final UserService userService;
    private final AlphaVantageService alphaVantageService;

    public PortfolioResponse getPortfolioWithSummary() {
        Portfolio portfolio = getCurrentUserPortfolio();
        User user = userService.getCurrentUser();

        List<HoldingResponse> holdingResponses = portfolio.getHoldings().stream()
                .map(this::toHoldingResponseWithCurrentPrice)
                .collect(Collectors.toList());

        BigDecimal totalCost = holdingResponses.stream()
                .map(HoldingResponse::getTotalCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal currentValue = holdingResponses.stream()
                .filter(h -> h.getCurrentPrice() != null)
                .map(h -> h.getCurrentPrice().multiply(BigDecimal.valueOf(h.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalGainLoss = currentValue.subtract(totalCost);
        BigDecimal gainLossPercent = totalCost.compareTo(BigDecimal.ZERO) > 0
                ? totalGainLoss.divide(totalCost, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100))
                : BigDecimal.ZERO;

        return new PortfolioResponse(
                portfolio.getId(),
                user.getId(),
                holdingResponses,
                totalCost,
                currentValue,
                totalGainLoss,
                gainLossPercent,
                portfolio.getCreatedAt()
        );
    }

    public Portfolio getCurrentUserPortfolio() {
        User user = userService.getCurrentUser();
        return portfolioRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Portfolio not found for current user"));
    }

    public Holding getHoldingBySymbol(Portfolio portfolio, String symbol) {
        return portfolio.getHoldings().stream()
                .filter(h -> h.getSymbol().equalsIgnoreCase(symbol))
                .findFirst()
                .orElse(null);
    }

    @Transactional
    public void updateHoldingAfterBuy(Portfolio portfolio, String symbol, int quantity, BigDecimal price) {
        Holding existingHolding = getHoldingBySymbol(portfolio, symbol);
        BigDecimal totalCost = BigDecimal.valueOf(quantity).multiply(price);

        if (existingHolding != null) {
            // Update existing holding with new average cost
            int newQuantity = existingHolding.getQuantity() + quantity;
            BigDecimal newTotalCost = existingHolding.getTotalCost().add(totalCost);
            BigDecimal newAverageCost = newTotalCost.divide(BigDecimal.valueOf(newQuantity), 4, RoundingMode.HALF_UP);

            existingHolding.setQuantity(newQuantity);
            existingHolding.setTotalCost(newTotalCost);
            existingHolding.setAverageCost(newAverageCost);
            holdingRepository.save(existingHolding);
        } else {
            // Create new holding
            Holding newHolding = Holding.builder()
                    .portfolio(portfolio)
                    .symbol(symbol)
                    .quantity(quantity)
                    .averageCost(price)
                    .totalCost(totalCost)
                    .build();
            portfolio.getHoldings().add(newHolding);
            holdingRepository.save(newHolding);
        }
    }

    @Transactional
    public boolean updateHoldingAfterSell(Portfolio portfolio, String symbol, int quantity, BigDecimal price) {
        Holding existingHolding = getHoldingBySymbol(portfolio, symbol);
        if (existingHolding == null || existingHolding.getQuantity() < quantity) {
            return false;
        }

        int newQuantity = existingHolding.getQuantity() - quantity;
        if (newQuantity == 0) {
            // Remove holding if quantity is zero
            portfolio.getHoldings().remove(existingHolding);
            holdingRepository.delete(existingHolding);
        } else {
            // FIFO: reduce quantity, keep average cost the same
            BigDecimal newTotalCost = existingHolding.getAverageCost().multiply(BigDecimal.valueOf(newQuantity));
            existingHolding.setQuantity(newQuantity);
            existingHolding.setTotalCost(newTotalCost);
            holdingRepository.save(existingHolding);
        }

        return true;
    }

    private HoldingResponse toHoldingResponseWithCurrentPrice(Holding holding) {
        BigDecimal currentPrice;
        try {
            currentPrice = alphaVantageService.getPrice(holding.getSymbol());
        } catch (Exception e) {
            currentPrice = null;
        }

        BigDecimal marketValue = currentPrice != null
                ? currentPrice.multiply(BigDecimal.valueOf(holding.getQuantity()))
                : null;

        BigDecimal gainLoss = currentPrice != null
                ? marketValue.subtract(holding.getTotalCost())
                : null;

        BigDecimal gainLossPercent = holding.getTotalCost().compareTo(BigDecimal.ZERO) > 0 && gainLoss != null
                ? gainLoss.divide(holding.getTotalCost(), 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100))
                : null;

        return new HoldingResponse(
                holding.getId(),
                holding.getSymbol(),
                holding.getQuantity(),
                holding.getAverageCost(),
                holding.getTotalCost(),
                currentPrice,
                marketValue,
                gainLoss,
                gainLossPercent,
                holding.getCreatedAt()
        );
    }
}
