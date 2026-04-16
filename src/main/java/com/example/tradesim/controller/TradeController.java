package com.example.tradesim.controller;

import com.example.tradesim.dto.TradeRequest;
import com.example.tradesim.dto.TradeResponse;
import com.example.tradesim.service.TradeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/api/trades")
@RequiredArgsConstructor
public class TradeController {
    private final TradeService tradeService;

    @PostMapping("/execute")
    public ResponseEntity<TradeResponse> executeTrade(
            @RequestBody TradeRequest request,
            Principal principal) {
        return ResponseEntity.ok(tradeService.executeTrade(principal.getName(), request));
    }
}
