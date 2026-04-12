package com.trading.backend.provider;

import com.trading.backend.model.Stock;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Component
public class TwelveDataProvider implements StockProvider{

    private final RestTemplate restTemplate;

    @Value("${twelvedata.api.key}")
    private String apiKey;

    public TwelveDataProvider(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public Stock getStock(String symbol) {
        try {


            String formattedSymbol = symbol.toUpperCase();//appL - > APPL

           /* if (symbol.contains(".")) {
                formattedSymbol = symbol.toUpperCase();
            }
            // if US stock → no suffix
            else if (symbol.length() <= 5) {
                formattedSymbol = symbol.toUpperCase();
            }
            // fallback → NSE
            else {
                formattedSymbol = symbol.toUpperCase() + ".NSE";
            }

            */

            String url = "https://api.twelvedata.com/quote?symbol=" + formattedSymbol + "&apikey=" + apiKey; //https://api.twelvedata.com/quote?symbol=APPL583aaed63b15495bb657509b3c8547fe
//https://api.twelvedata.com/quote?symbol=TSLA583aaed63b15495bb657509b3c8547fe
            Map response = restTemplate.getForObject(url, Map.class);
            System.out.println(response);

            if (response == null || response.get("close") == null) {
                return new Stock(symbol, "Not Found", 0.0, 0);
            }

            String name = (String) response.get("name");
            Double price = Double.parseDouble((String) response.get("close"));
            double change = Double.parseDouble((String) response.get("percent_change"));

            return new Stock(symbol, name, price, change);

        } catch (Exception e) {
            e.printStackTrace();
            return new Stock(symbol, "API Error", 0.0, 0);
        }
    }

    @Override
    public List<Map<String, Object>> getHistory(String symbol, String interval) {
        try {
            String formattedSymbol = symbol.toUpperCase();

            String url = "https://api.twelvedata.com/time_series"
                    + "?symbol=" + formattedSymbol
                    + "&interval=" + interval
                    + "&outputsize=30"
                    + "&apikey=" + apiKey;

            Map response = restTemplate.getForObject(url, Map.class);

            if (response == null || response.get("values") == null) {
                return List.of();
            }

            return (List<Map<String, Object>>) response.get("values");

        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }
}
