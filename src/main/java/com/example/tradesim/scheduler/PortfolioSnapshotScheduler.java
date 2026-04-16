package com.example.tradesim.scheduler;

import com.example.tradesim.entity.Holding;
import com.example.tradesim.entity.PortfolioSnapshot;
import com.example.tradesim.entity.User;
import com.example.tradesim.repository.HoldingRepository;
import com.example.tradesim.repository.PortfolioSnapshotRepository;
import com.example.tradesim.repository.UserRepository;
import com.example.tradesim.service.FinnhubService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class PortfolioSnapshotScheduler {

    private final UserRepository userRepository;
    private final HoldingRepository holdingRepository;
    private final PortfolioSnapshotRepository snapshotRepository;
    private final FinnhubService finnhubService;

    // Runs every day at midnight
    @Scheduled(cron = "0 0 0 * * *")
    public void takeNightlySnapshot() {
        List<User> allUsers = userRepository.findAll();

        for (User user : allUsers) {
            try {
                List<Holding> holdings = holdingRepository.findByUser(user);

                // Calculate live portfolio value
                BigDecimal portfolioValue = holdings.stream()
                        .map(h -> {
                            BigDecimal price = finnhubService
                                    .getQuote(h.getSymbol()).getCurrentPrice();
                            return price.multiply(BigDecimal.valueOf(h.getQuantity()));
                        })
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                // Save snapshot (skip if one already exists for today)
                LocalDate today = LocalDate.now();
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
            } catch (Exception e) {
                // Don't let one user's failure stop others
                System.err.println("Snapshot failed for user: " + user.getUsername());
            }
        }
    }
}