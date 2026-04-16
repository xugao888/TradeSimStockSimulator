package com.example.tradesim.entity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;


@Entity
@Table(name = "trades")
@Data
@NoArgsConstructor
public class Trade {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private String symbol;

    @Enumerated(EnumType.STRING)
    private TradeType type; // BUY or SELL

    private int quantity;
    private BigDecimal priceAtTrade;
    private BigDecimal totalValue;
    private LocalDateTime tradeTime = LocalDateTime.now();
}
