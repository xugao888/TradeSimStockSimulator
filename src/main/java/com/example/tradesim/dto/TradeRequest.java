package com.example.tradesim.dto;

import lombok.Data;

@Data
public class TradeRequest {
    private String symbol;
    private int quantity;
    private String tradeType; // "BUY" or "SELL"
}
