package com.trading.backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
public class NewsService {

    @Value("${finnhub.api.key}")
    private String apiKey;

    public List<Map<String,Object>> getNews(String symbol){
        LocalDate today = LocalDate.now();
        LocalDate past = today.minusDays(7);

        String url = "https://finnhub.io/api/v1/company-news"
                + "?symbol=" + symbol
                + "&from=" + past
                + "&to=" + today
                + "&token=" + apiKey;

        RestTemplate rest = new RestTemplate();
        List<Map<String, Object>> response = rest.getForObject(url, List.class);

        return response;
    }
}

