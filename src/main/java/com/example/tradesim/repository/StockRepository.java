package com.example.tradesim.repository;

import com.example.tradesim.entity.Stock;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * StockRepository handles all database operations for the Stock entity.
 */

public interface StockRepository extends JpaRepository<Stock, Long> {
    Optional<Stock> findBySymbol(String symbol);
    List<Stock> findBySector(String sector);

}
