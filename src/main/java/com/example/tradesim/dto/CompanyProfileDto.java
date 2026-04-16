package com.example.tradesim.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CompanyProfileDto {
    private String symbol;
    private String name;
    private String exchange;
    private String sector;
    private BigDecimal marketCap;
    private String logo;

}
