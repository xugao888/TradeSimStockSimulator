package com.example.tradesim.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class TradeHistoryDto {
    private Long tradeId;
    private String symbol;
    private String tradeType;       // BUY or SELL
    private int quantity;
    private BigDecimal priceAtTrade;
    private BigDecimal totalValue;
    private LocalDateTime tradeTime;
}
