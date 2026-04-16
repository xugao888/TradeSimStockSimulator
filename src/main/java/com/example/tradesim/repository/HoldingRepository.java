package com.example.tradesim.repository;

import com.example.tradesim.entity.Holding;
import com.example.tradesim.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * HoldingRepository handles all database operations for the Holding entity.
 */
public interface HoldingRepository extends JpaRepository<Holding, Long> {
    List<Holding> findByUser(User user);
    Optional<Holding> findByUserAndSymbol(User user, String symbol);
}
