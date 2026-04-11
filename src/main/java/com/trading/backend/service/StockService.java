package com.trading.backend.service;

import com.trading.backend.model.Stock;
import com.trading.backend.provider.StockProvider;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
public class StockService {

    private final StockProvider stockProvider;

    public StockService(StockProvider stockProvider) {
        this.stockProvider = stockProvider;
    }

    public Stock getStock(String symbol) {
        return stockProvider.getStock(symbol);
    }

    public List<Stock> compareStocks(List<String> symbols) {
        return Collections.emptyList();
    }

    public List<Map<String, Object>> getHistory(String symbol, String interval) {
        return stockProvider.getHistory(symbol, interval);
    }
}
