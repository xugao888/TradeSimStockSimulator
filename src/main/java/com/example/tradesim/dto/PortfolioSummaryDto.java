package com.example.tradesim.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@AllArgsConstructor
public class PortfolioSummaryDto {
    private BigDecimal cashBalance;          // uninvested cash
    private BigDecimal investedValue;        // total cost of all holdings
    private BigDecimal currentPortfolioValue; // live value of all holdings
    private BigDecimal totalGainLoss;        // overall profit or loss
    private BigDecimal totalGainLossPercent;
    private BigDecimal totalAccountValue;    // cash + currentPortfolioValue
    private List<HoldingDetailDto> holdings;
}
