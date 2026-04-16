package com.example.tradesim.controller;

import com.example.tradesim.dto.CompanyProfileDto;
import com.example.tradesim.dto.StockQuoteDto;
import com.example.tradesim.service.FinnhubService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stocks")
@RequiredArgsConstructor
public class StockController {
    private final FinnhubService finnhubService;

    @GetMapping("/quote/{symbol}")
    public ResponseEntity<StockQuoteDto> getQuote(@PathVariable String symbol) {
        return ResponseEntity.ok(finnhubService.getQuote(symbol.toUpperCase()));
    }

    @GetMapping("/profile/{symbol}")
    public ResponseEntity<CompanyProfileDto> getProfile(@PathVariable String symbol) {
        return ResponseEntity.ok(finnhubService.getCompanyProfile(symbol.toUpperCase()));
    }
}
