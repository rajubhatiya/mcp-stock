package com.rbhatiya.stockexchangeserver.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

@Service
public class StockService {

    @Tool(description = "Get the stock price for company")
    public double getStockPrice(String companyName) {
        return switch (companyName.toUpperCase()) {
            case "AAPL" -> 150.00;
            case "GOOGL" -> 2800.00;
            case "MSFT" -> 300.00;
            case "AMZN" -> 3300.00;
            default -> 0.00;
        };
    }

}
