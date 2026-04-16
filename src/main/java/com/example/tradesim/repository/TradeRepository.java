package com.example.tradesim.repository;

import com.example.tradesim.entity.Trade;
import com.example.tradesim.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * TradeRepository handles all database operations for the Trade entity.
 */
public interface TradeRepository extends JpaRepository<Trade, Long> {
    List<Trade> findByUserOrderByTradeTimeDesc(User user);
}
