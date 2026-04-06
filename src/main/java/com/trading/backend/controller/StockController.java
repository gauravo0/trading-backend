package com.trading.backend.controller;

import com.trading.backend.model.Stock;
import com.trading.backend.service.StockService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stocks")
@CrossOrigin("*")
public class StockController {
    private final StockService stockService;

    public StockController(StockService stockService) {
        this.stockService = stockService;
    }

    @GetMapping("/{symbol}")
    public Stock getStock(@PathVariable String symbol) {
        return stockService.getStock(symbol);
    }

    @PostMapping("/compare")
    public List<Stock> compare(@RequestBody List<String> symbols) {
        return stockService.compareStocks(symbols);
    }
}
