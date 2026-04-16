package com.example.tradesim.service;

import com.example.tradesim.dto.CompanyProfileDto;
import com.example.tradesim.dto.StockQuoteDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.Map;

/**
 * FinnhubService is responsible for all communication with the Finnhub API.
 * It fetches live stock prices and company profile information.
 * This is the only class in the project that talks to an external API.
 * Finnhub free tier allows 60 API calls per minute.
 * API docs: https://finnhub.io/docs/api
 */

@Service
public class FinnhubService {

    // @Value injects values from application.properties at startup
    // ${finnhub.api.key} maps to: finnhub.api.key=your_key_here
    @Value("${finnhub.api.key}")
    private String apiKey;
    @Value("${finnhub.api.base-url}")
    private String baseUrl;

    private final RestTemplate restTemplate = new RestTemplate();


    /**
     * Fetches the live stock quote for a given symbol from Finnhub.
     * The Finnhub /quote endpoint returns single-letter field names
     * which we map to readable field names in StockQuoteDto.
     *
     * Finnhub response fields:
     * c = current price, d = change, dp = change percent,
     * h = high, l = low, o = open, pc = previous close
     *
     * @param symbol the stock ticker e.g. "AAPL", "TSLA"
     * @return StockQuoteDto with live price data
     */

    public StockQuoteDto getQuote(String symbol) {
        String url = baseUrl + "/quote?symbol=" + symbol + "&token=" + apiKey;

        Map response = restTemplate.getForObject(url, Map.class);

        StockQuoteDto dto = new StockQuoteDto();
        dto.setSymbol(symbol);
        dto.setCurrentPrice(toBigDecimal(response.get("c"))); //current price
        dto.setChange(toBigDecimal(response.get("d"))); //price change
        dto.setChangePercent(toBigDecimal(response.get("dp"))); //percent change
        dto.setHighPrice(toBigDecimal(response.get("h"))); //day high
        dto.setLowPrice(toBigDecimal(response.get("l"))); //day low
        dto.setOpenPrice(toBigDecimal(response.get("o")));//open price
        dto.setPreviousClose(toBigDecimal(response.get("pc")));// previous close
        return dto;
    }

    /**
     * Fetches the company profile for a given symbol from Finnhub.
     * Used to display company name, sector and exchange alongside price data.
     * @param symbol stock ticker
     * @return CompanyProfileDto with company information
     */
    public CompanyProfileDto getCompanyProfile(String symbol) {

        // Build the full URL with symbol and API key as query parameters
        String url = baseUrl + "/stock/profile2?symbol=" + symbol + "&token=" + apiKey;

        Map response = restTemplate.getForObject(url, Map.class);

        CompanyProfileDto dto = new CompanyProfileDto();
        dto.setSymbol(symbol);
        dto.setName((String) response.get("name")); //company name
        dto.setExchange((String) response.get("exchange")); //exchange
        dto.setSector((String) response.get("finnhubIndustry")); // indurstry
        dto.setMarketCap(toBigDecimal(response.get("marketCapitalization")));
        dto.setLogo((String) response.get("logo")); //company logo URL
        return dto;
    }
    /**
     * Safely converts an Object from the API response to BigDecimal.
     * BigDecimal for all values to avoid floating point precision errors that double/float can cause with money calculations.
     * @param value the raw value from the Finnhub API response Map
     * @return BigDecimal representation, or ZERO if value is null
     */
    private BigDecimal toBigDecimal(Object value) {
        if (value == null) return BigDecimal.ZERO;
        return new BigDecimal(value.toString());
    }
}
