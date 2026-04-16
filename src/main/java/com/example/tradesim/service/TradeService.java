package com.example.tradesim.service;

import com.example.tradesim.dto.StockQuoteDto;
import com.example.tradesim.dto.TradeRequest;
import com.example.tradesim.dto.TradeResponse;
import com.example.tradesim.entity.Holding;
import com.example.tradesim.entity.Trade;
import com.example.tradesim.entity.TradeType;
import com.example.tradesim.entity.User;
import com.example.tradesim.repository.HoldingRepository;
import com.example.tradesim.repository.TradeRepository;
import com.example.tradesim.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * TradeService handles the core trading business logic.
 * It processes buy and sell orders, updates user balances, manages holdings, and records every trade in the database.
 * All calculations happen here.
 */
@Service
@RequiredArgsConstructor
public class TradeService {
    private final UserRepository userRepository;
    private final HoldingRepository holdingRepository;
    private final TradeRepository tradeRepository;
    private final FinnhubService finnhubService; // for fetching live price at trade time

    @Transactional
    //Load users
    public TradeResponse executeTrade(String username, TradeRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Fetch the LIVE price from Finnhub at the moment of the trade
        // This ensures the user pays/receives the actual current market price
        StockQuoteDto quote = finnhubService.getQuote(request.getSymbol());
        BigDecimal currentPrice = quote.getCurrentPrice();
        // Calculate total cost/value of this trade
        BigDecimal totalCost = currentPrice.multiply(BigDecimal.valueOf(request.getQuantity()));

        // Route to the appropriate method based on trade type
        if (request.getTradeType().equals("BUY")) {
            return executeBuy(user, request, currentPrice, totalCost);
        } else if (request.getTradeType().equals("SELL")) {
            return executeSell(user, request, currentPrice, totalCost);
        }
        throw new RuntimeException("Invalid trade type");
    }

    /**
     * Execute a BUY order.
     * Deduct cost from balance, updates or creates the holding, recalculates average buy price, and records the trade.
     * @param user the user making the purchase
     * @param request trade details (symbol, quantity)
     * @param price live price per share at time of trade
     * @param totalCost total amount to deduct from balance
     * @return TradeResponse with confirmation details
     */
    private TradeResponse executeBuy(User user, TradeRequest request,
                                     BigDecimal price, BigDecimal totalCost) {
        // Check user has enough balance
        if (user.getBalance().compareTo(totalCost) < 0) {
            throw new RuntimeException("Insufficient balance");
        }
        // Deduct balance
        user.setBalance(user.getBalance().subtract(totalCost));
        userRepository.save(user);

        // Update or create holding
        Holding holding = holdingRepository
                .findByUserAndSymbol(user, request.getSymbol())
                .orElse(new Holding());

        holding.setUser(user);
        holding.setSymbol(request.getSymbol());

        // Recalculate average buy price
        int newQuantity = holding.getQuantity() + request.getQuantity();
        BigDecimal existingValue = holding.getAvgBuyPrice() != null
                ? holding.getAvgBuyPrice().multiply(BigDecimal.valueOf(holding.getQuantity()))
                : BigDecimal.ZERO;
        BigDecimal newAvg = existingValue.add(totalCost)
                .divide(BigDecimal.valueOf(newQuantity), 2, RoundingMode.HALF_UP);

        holding.setQuantity(newQuantity);
        holding.setAvgBuyPrice(newAvg);
        holdingRepository.save(holding);

        // Record the trade
        recordTrade(user, request, price, totalCost, TradeType.BUY);

        return new TradeResponse(request.getSymbol(), request.getQuantity(),
                price, totalCost, user.getBalance(), "Buy successful");
    }

    /** Sell
     * @param user the user selling shares
     * @param request trade details
     * @param price live price per share at time of trade
     * @param totalValue total amount to add to balance
     * @return TradeResponse with confirmation details
     */
    private TradeResponse executeSell(User user, TradeRequest request,
                                      BigDecimal price, BigDecimal totalValue) {
        // Find the holding — user can only sell what they own
        Holding holding = holdingRepository
                .findByUserAndSymbol(user, request.getSymbol())
                .orElseThrow(() -> new RuntimeException("You don't own this stock"));
        // Check if enough balance
        if (holding.getQuantity() < request.getQuantity()) {
            throw new RuntimeException("Insufficient shares to sell");
        }

        // Add proceeds to balance
        user.setBalance(user.getBalance().add(totalValue));
        userRepository.save(user);

        // Update or remove holding
        int remainingQuantity = holding.getQuantity() - request.getQuantity();
        if (remainingQuantity == 0) {
            holdingRepository.delete(holding);
        } else {
            holding.setQuantity(remainingQuantity);
            holdingRepository.save(holding);
        }
        // Record the trade
        recordTrade(user, request, price, totalValue, TradeType.SELL);

        return new TradeResponse(request.getSymbol(), request.getQuantity(),
                price, totalValue, user.getBalance(), "Sell successful");
    }

    /**
     * Records a completed trade in the trades table.
     * Every buy and sell creates a new row.
     * @param user the user who made the trade
     * @param request original trade request details
     * @param price price per share at time of trade
     * @param total total monetary value of the trade
     * @param type BUY or SELL
     */
    private void recordTrade(User user, TradeRequest request,
                             BigDecimal price, BigDecimal total, TradeType type) {
        Trade trade = new Trade();
        trade.setUser(user);
        trade.setSymbol(request.getSymbol());
        trade.setType(type);
        trade.setQuantity(request.getQuantity());
        trade.setPriceAtTrade(price); //snapshot of price at trade time
        trade.setTotalValue(total);
        // tradeTime is set automatically by the entity default value
        tradeRepository.save(trade);
    }
}
