package com.example.tradesim.service;

import com.example.tradesim.dto.CompanyProfileDto;
import com.example.tradesim.dto.HoldingDetailDto;
import com.example.tradesim.dto.PortfolioSummaryDto;
import com.example.tradesim.dto.StockQuoteDto;
import com.example.tradesim.dto.TradeHistoryDto;
import com.example.tradesim.entity.Holding;
import com.example.tradesim.entity.PortfolioSnapshot;
import com.example.tradesim.entity.Trade;
import com.example.tradesim.entity.User;
import com.example.tradesim.repository.HoldingRepository;
import com.example.tradesim.repository.PortfolioSnapshotRepository;
import com.example.tradesim.repository.TradeRepository;
import com.example.tradesim.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * PortfolioService calculates and returns portfolio data for a user.
 * It combines data from the database (holdings, trades) with live prices from Finnhub to calculate real-time profit and loss figures.
 * This service does not modify any financial data.
 * All writes (buying, selling) happen in TradeService.
 */
@Service
@RequiredArgsConstructor
public class PortfolioService {

    private final UserRepository userRepository;
    private final HoldingRepository holdingRepository;
    private final TradeRepository tradeRepository;
    private final FinnhubService finnhubService;
    private final PortfolioSnapshotRepository snapshotRepository;
    /**
     * Portfolio Summary - Build a complete portfolio summary for the logged in user.
     * For each holding, fetches the live price from Finnhub and calculates, gain/loss against the average buy price.
     * Note: This makes one Finnhub API call per holding. With 10 holdings that's 10 API calls — fine for the free tier (60/min).
     * @param username the logged in user
     * @return PortfolioSummaryDto with live P&L for all holdings
     */
    public PortfolioSummaryDto getPortfolioSummary(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Get all current holdings for this user from the database
        List<Holding> holdings = holdingRepository.findByUser(user);

        // Build detailed P&L data for each holding using live prices
        List<HoldingDetailDto> holdingDetails = new ArrayList<>();
        for (Holding h : holdings) {
            holdingDetails.add(buildHoldingDetail(h));
        }

        // Sum totals across all holdings
        BigDecimal investedValue = BigDecimal.ZERO;
        for (HoldingDetailDto h : holdingDetails) {
            investedValue = investedValue.add(h.getTotalCost());
        }
        // Sum the current market value of all holdings (live prices)
        BigDecimal currentPortfolioValue = BigDecimal.ZERO;
        for (HoldingDetailDto h : holdingDetails) {
            currentPortfolioValue = currentPortfolioValue.add(h.getCurrentValue());
        }

        // Total gain/loss = current market value - what was paid
        // Positive = profit, Negative = loss
        BigDecimal totalGainLoss = currentPortfolioValue.subtract(investedValue);

        // Calculate gain/loss as a percentage
        // Guard against division by zero if user has no holdings
        BigDecimal totalGainLossPercent = investedValue.compareTo(BigDecimal.ZERO) == 0
                ? BigDecimal.ZERO
                : totalGainLoss.divide(investedValue, 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"))
                .setScale(2, RoundingMode.HALF_UP);

        // Total account value = uninvested cash + current market value of holdings
        BigDecimal totalAccountValue = user.getBalance().add(currentPortfolioValue);

        return new PortfolioSummaryDto(
                user.getBalance(),
                investedValue,
                currentPortfolioValue,
                totalGainLoss.setScale(2, RoundingMode.HALF_UP),
                totalGainLossPercent,
                totalAccountValue.setScale(2, RoundingMode.HALF_UP),
                holdingDetails
        );
    }

    /**
     * Holding Detail P&L data for a single holding.
     * Fetches the live price from Finnhub and calculates gain/loss against the average buy price stored in the database.
     * @param holding the holding entity from the database
     * @return HoldingDetailDto with live price and calculated P&L
     */
    private HoldingDetailDto buildHoldingDetail(Holding holding) {
        // Fetch live price from Finnhub
        StockQuoteDto quote = finnhubService.getQuote(holding.getSymbol());
        BigDecimal currentPrice = quote.getCurrentPrice();

        BigDecimal totalCost = holding.getAvgBuyPrice()
                .multiply(BigDecimal.valueOf(holding.getQuantity()));

        BigDecimal currentValue = currentPrice
                .multiply(BigDecimal.valueOf(holding.getQuantity()));

        BigDecimal gainLoss = currentValue.subtract(totalCost);

        BigDecimal gainLossPercent = totalCost.compareTo(BigDecimal.ZERO) == 0
                ? BigDecimal.ZERO
                : gainLoss.divide(totalCost, 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"))
                .setScale(2, RoundingMode.HALF_UP);

        // Try to get company name — fall back to symbol if not found
        String companyName;
        try {
            CompanyProfileDto profile = finnhubService
                    .getCompanyProfile(holding.getSymbol());
            companyName = profile.getName() != null
                    ? profile.getName()
                    : holding.getSymbol();
        } catch (Exception e) {
            companyName = holding.getSymbol();
        }

        return new HoldingDetailDto(
                holding.getSymbol(),
                companyName,
                holding.getQuantity(),
                holding.getAvgBuyPrice(),
                currentPrice,
                currentValue.setScale(2, RoundingMode.HALF_UP),
                totalCost.setScale(2, RoundingMode.HALF_UP),
                gainLoss.setScale(2, RoundingMode.HALF_UP),
                gainLossPercent,
                gainLoss.compareTo(BigDecimal.ZERO) >= 0
        );
    }

    /**
     * Trade History - returns the full trade history for a user, newest first.
     * Converts Trade entities to TradeHistoryDtos so the raw database objects are never exposed to the frontend.
     * @param username the logged in user
     * @return list of TradeHistoryDto ordered by most recent first
     */
    public List<TradeHistoryDto> getTradeHistory(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Repository method name tells Spring to order by tradeTime descending
        // So the most recent trade appears first in the list
        List<Trade> trades = tradeRepository
                .findByUserOrderByTradeTimeDesc(user);
        // Convert each Trade entity to a TradeHistoryDto
        List<TradeHistoryDto> result = new ArrayList<>();
        for (Trade trade : trades) {
            TradeHistoryDto dto = new TradeHistoryDto(
                    trade.getId(),
                    trade.getSymbol(),
                    trade.getType().name(), // converts enum to string: "BUY" or "SELL"
                    trade.getQuantity(),
                    trade.getPriceAtTrade(),
                    trade.getTotalValue(),
                    trade.getTradeTime()
            );
            result.add(dto);
        }
        return result;
    }

    /**
     * Snapshot History - Returns the historical portfolio snapshots for a user.
     * Used to show portfolio value over time on a chart.
     * Snapshots are created nightly by PortfolioSnapshotScheduler.
     * @param username the logged in user
     * @return list of snapshots ordered by date ascending (oldest first)
     */
    public List<PortfolioSnapshot> getSnapshotHistory(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return snapshotRepository.findByUserOrderBySnapshotDateAsc(user);
    }

    /**
     * Save Snapshot (called by scheduler)
     * Called by PortfolioSnapshotScheduler every night at midnight.
     * Calculates the total portfolio value using live prices and saves one row per user per day. Skips if a snapshot already exists for today.
     * @param user the user to snapshot
     * @param holdings the user's current holdings
     */
    public void saveSnapshot(User user, List<Holding> holdings) {
        // Calculate total portfolio value using live prices
        BigDecimal portfolioValue = BigDecimal.ZERO;
        for (Holding h : holdings) {
            BigDecimal price = finnhubService
                    .getQuote(h.getSymbol()).getCurrentPrice();
            BigDecimal holdingValue = price.multiply(
                    BigDecimal.valueOf(h.getQuantity()));
            portfolioValue = portfolioValue.add(holdingValue);
        }

        LocalDate today = LocalDate.now();
        // Only save one snapshot per user per day
        // The UNIQUE constraint on (user_id, snapshot_date) enforces this in DB
        boolean exists = snapshotRepository
                .existsByUserAndSnapshotDate(user, today);

        if (!exists) {
            PortfolioSnapshot snapshot = new PortfolioSnapshot();
            snapshot.setUser(user);
            snapshot.setSnapshotDate(today);
            snapshot.setTotalValue(portfolioValue);
            snapshot.setCashBalance(user.getBalance());
            snapshotRepository.save(snapshot);
        }
    }
}