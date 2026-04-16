package com.example.tradesim.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class StockQuoteDto {
    private String symbol;
    private BigDecimal currentPrice;   // c
    private BigDecimal change;          // d
    private BigDecimal changePercent;   // dp
    private BigDecimal highPrice;       // h
    private BigDecimal lowPrice;        // l
    private BigDecimal openPrice;       // o
    private BigDecimal previousClose;   // pc
}
