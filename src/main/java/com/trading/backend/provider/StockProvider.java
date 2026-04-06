package com.trading.backend.provider;

import com.trading.backend.model.Stock;

public interface StockProvider {
    Stock getStock(String symbol);
}
