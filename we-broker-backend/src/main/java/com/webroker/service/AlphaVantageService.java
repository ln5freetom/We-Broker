package com.webroker.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.webroker.config.AlphaVantageConfig;
import com.webroker.domain.dto.response.StockQuoteResponse;
import com.webroker.exception.BadRequestException;
import com.webroker.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AlphaVantageService {

    private final AlphaVantageConfig alphaVantageConfig;
    private final RestClient alphaVantageRestClient;
    private final ObjectMapper objectMapper;

    @Cacheable(value = "quotes", key = "#symbol", sync = true)
    public StockQuoteResponse getQuote(String symbol) {
        String response = alphaVantageRestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/query")
                        .queryParam("function", "GLOBAL_QUOTE")
                        .queryParam("symbol", symbol)
                        .queryParam("apikey", alphaVantageConfig.getApiKey())
                        .build())
                .retrieve()
                .body(String.class);

        try {
            JsonNode root = objectMapper.readTree(response);
            JsonNode globalQuote = root.get("Global Quote");

            if (globalQuote == null || globalQuote.get("01. symbol") == null) {
                throw new ResourceNotFoundException("No quote found for symbol: " + symbol);
            }

            String symbolResponse = getText(globalQuote, "01. symbol");
            if (symbolResponse.isEmpty()) {
                throw new ResourceNotFoundException("No quote found for symbol: " + symbol);
            }

            return StockQuoteResponse.builder()
                    .symbol(symbolResponse)
                    .price(getDecimal(globalQuote, "05. price"))
                    .change(getDecimal(globalQuote, "09. change"))
                    .changePercent(getDecimal(globalQuote, "10. change percent").movePointLeft(2))
                    .high(getDecimal(globalQuote, "03. high"))
                    .low(getDecimal(globalQuote, "04. low"))
                    .open(getDecimal(globalQuote, "02. open"))
                    .previousClose(getDecimal(globalQuote, "08. previous close"))
                    .volume(getLong(globalQuote, "06. volume"))
                    .build();
        } catch (Exception e) {
            log.error("Error parsing Alpha Vantage response for symbol {}: {}", symbol, e.getMessage());
            throw new BadRequestException("Failed to get quote for " + symbol);
        }
    }

    @Cacheable(value = "stockSearch", key = "#keyword", sync = true)
    public List<StockQuoteResponse> searchStocks(String keyword) {
        String response = alphaVantageRestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/query")
                        .queryParam("function", "SYMBOL_SEARCH")
                        .queryParam("keywords", keyword)
                        .queryParam("apikey", alphaVantageConfig.getApiKey())
                        .build())
                .retrieve()
                .body(String.class);

        List<StockQuoteResponse> results = new ArrayList<>();
        try {
            JsonNode root = objectMapper.readTree(response);
            JsonNode matches = root.get("bestMatches");

            if (matches != null && matches.isArray()) {
                for (JsonNode match : matches) {
                    String symbol = getText(match, "1. symbol");
                    if (!symbol.isEmpty()) {
                        // We just get basic info from search, for full quotes use getQuote
                        StockQuoteResponse quote = new StockQuoteResponse(
                                symbol,
                                null,
                                null,
                                null,
                                null,
                                null,
                                null,
                                null,
                                null
                        );
                        results.add(quote);
                    }
                }
            }
            return results;
        } catch (Exception e) {
            log.error("Error searching stocks with keyword {}: {}", keyword, e.getMessage());
            throw new BadRequestException("Failed to search stocks");
        }
    }

    @Cacheable(value = "prices", key = "#symbol", sync = true)
    public BigDecimal getPrice(String symbol) {
        StockQuoteResponse quote = getQuote(symbol);
        return quote.getPrice();
    }

    private String getText(JsonNode node, String field) {
        JsonNode value = node.get(field);
        return value != null ? value.asText() : "";
    }

    private BigDecimal getDecimal(JsonNode node, String field) {
        String text = getText(node, field);
        if (text.isEmpty()) {
            return BigDecimal.ZERO;
        }
        try {
            return new BigDecimal(text);
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }

    private Long getLong(JsonNode node, String field) {
        String text = getText(node, field);
        if (text.isEmpty()) {
            return 0L;
        }
        try {
            return Long.parseLong(text);
        } catch (NumberFormatException e) {
            return 0L;
        }
    }
}
