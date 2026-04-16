package com.example.tradesim.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class LoginResponse {
    private String token;
    private String username;
    private BigDecimal balance;
}
