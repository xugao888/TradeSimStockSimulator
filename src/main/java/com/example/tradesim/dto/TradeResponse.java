package com.example.tradesim.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
@Data
@AllArgsConstructor
public class TradeResponse {
    private String symbol;
    private int quantity;
    private BigDecimal priceAtTrade;
    private BigDecimal totalValue;
    private BigDecimal remainingBalance;
    private String message;
}
