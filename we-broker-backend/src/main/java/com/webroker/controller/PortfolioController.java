package com.webroker.controller;

import com.webroker.domain.dto.response.PortfolioResponse;
import com.webroker.service.PortfolioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/portfolio")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER')")
@Tag(name = "Portfolio", description = "Portfolio management endpoints")
public class PortfolioController {

    private final PortfolioService portfolioService;

    @GetMapping
    @Operation(summary = "Get portfolio with holdings and current market values")
    public ResponseEntity<PortfolioResponse> getPortfolio() {
        PortfolioResponse response = portfolioService.getPortfolioWithSummary();
        return ResponseEntity.ok(response);
    }
}
