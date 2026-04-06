package com.trading.backend.model;

public class Stock {
    private String symbol;
    private String name;
    private String price;
    private double percentChange;

    public Stock(String symbol, String name, String price, double percentChange) {
        this.symbol = symbol;
        this.name = name;
        this.price = price;
        this.percentChange = percentChange;
    }

    public String getSymbol() { return symbol; }
    public String getName() { return name; }
    public String  getPrice() { return price; }
    public double getPercentChange() { return percentChange; }
}
