package com.example.tradesim.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class HoldingDetailDto {
    private String symbol;
    private String companyName;
    private int quantity;
    private BigDecimal avgBuyPrice;       // what they paid per share
    private BigDecimal currentPrice;      // live from Finnhub
    private BigDecimal currentValue;      // currentPrice × quantity
    private BigDecimal totalCost;         // avgBuyPrice × quantity
    private BigDecimal gainLoss;          // currentValue - totalCost
    private BigDecimal gainLossPercent;   // (gainLoss / totalCost) × 100
    private boolean isProfit;             // true if green, false if red
}
