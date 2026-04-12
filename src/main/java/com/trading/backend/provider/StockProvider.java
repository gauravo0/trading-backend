package com.trading.backend.provider;

import com.trading.backend.model.Stock;

import java.util.List;
import java.util.Map;

public interface StockProvider {
    Stock getStock(String symbol);
    List<Map<String, Object>> getHistory(String symbol, String interval);
}
