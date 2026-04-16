package com.example.tradesim.repository;

import com.example.tradesim.entity.PortfolioSnapshot;
import com.example.tradesim.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

/**
 * PortfolioSnapshotRepository handles database operations for portfolio snapshots.
 */
public interface PortfolioSnapshotRepository extends JpaRepository<PortfolioSnapshot, Long> {
    List<PortfolioSnapshot> findByUserOrderBySnapshotDateAsc(User user);
    boolean existsByUserAndSnapshotDate(User user, LocalDate date);
}
