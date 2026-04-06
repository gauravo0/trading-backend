package com.trading.backend.service;

import com.trading.backend.model.Stock;
import com.trading.backend.provider.StockProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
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
        List<Stock> list = new ArrayList<>();

        for (String s : symbols) {
            list.add(new Stock(s, "Sample " + s, Math.random() * 1000, Math.random() * 5));
        }

        return list;
    }
}
