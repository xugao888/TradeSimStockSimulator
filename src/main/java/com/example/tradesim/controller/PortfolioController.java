package com.example.tradesim.controller;

import com.example.tradesim.dto.HoldingDetailDto;
import com.example.tradesim.dto.PortfolioSummaryDto;
import com.example.tradesim.dto.TradeHistoryDto;
import com.example.tradesim.entity.PortfolioSnapshot;
import com.example.tradesim.service.PortfolioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/portfolio")
@RequiredArgsConstructor
public class PortfolioController {

    private final PortfolioService portfolioService;

    @GetMapping("/summary")
    public ResponseEntity<PortfolioSummaryDto> getSummary(Principal principal) {
        return ResponseEntity.ok(
                portfolioService.getPortfolioSummary(principal.getName()));
    }

    @GetMapping("/trades")
    public ResponseEntity<List<TradeHistoryDto>> getTradeHistory(
            Principal principal) {
        return ResponseEntity.ok(
                portfolioService.getTradeHistory(principal.getName()));
    }

    @GetMapping("/history")
    public ResponseEntity<List<PortfolioSnapshot>> getHistory(
            Principal principal) {
        return ResponseEntity.ok(
                portfolioService.getSnapshotHistory(principal.getName()));
    }
}