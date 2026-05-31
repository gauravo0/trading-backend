package com.trading.backend.controller;

import com.trading.backend.service.AIService;
import com.trading.backend.service.NewsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RestController
@RequestMapping("/api/news")
@CrossOrigin("*")
public class NewsController {

    @Autowired
    private NewsService newsService;

    @Autowired
    private AIService aiService;

    @GetMapping("/{symbol}")
    public Map<String, Object> getNews(@PathVariable String symbol) {

        List<Map<String, Object>> articles = newsService.getNews(symbol);

        // 🔥 STEP 1: Limit first (performance)
        List<Map<String, Object>> topArticles = articles.stream()
                .limit(5)
                .collect(java.util.stream.Collectors.toList());

        int score = 0;

        // 🔥 STEP 2: Add sentiment FIRST
        for (Map<String, Object> article : topArticles) {

            String headline = (String) article.get("headline");

            String sentiment = aiService.analyzeSentiment(headline);

            // 🔥 Clean AI response
            sentiment = sentiment.toLowerCase().trim();

            if (sentiment.contains("positive")) sentiment = "Positive";
            else if (sentiment.contains("negative")) sentiment = "Negative";
            else sentiment = "Neutral";

            article.put("sentiment", sentiment);

            // 🔥 Score calculation
            if ("Positive".equals(sentiment)) score++;
            else if ("Negative".equals(sentiment)) score--;

            // 🔥 SAFE timestamp conversion
            Number ts = (Number) article.get("datetime");
            long timestamp = ts.longValue();

            LocalDateTime date = Instant.ofEpochSecond(timestamp)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDateTime();

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");

            article.put("time", date.format(formatter));

            if(article.containsKey("datetime")){
                article.remove("datetime");
            }
            if (article.containsKey("image")){
                article.remove("image");
            }
            if(article.containsKey("url")){
                article.remove("url");
            }
        }

        // 🔥 STEP 3: Overall sentiment
        String overall =
                score > 0 ? "Bullish" :
                        score < 0 ? "Bearish" :
                                "Neutral";

        // 🔥 STEP 4: Confidence
        int total = topArticles.size();
        double confidence = total == 0 ? 0 : (Math.abs(score) * 100.0) / total;

        // 🔥 STEP 5: Insight (VERY IMPORTANT FEATURE)
        String insight;

        if (score > 0)
            insight = "📈 News sentiment is bullish. Market confidence is positive.";
        else if (score < 0)
            insight = "📉 News sentiment is bearish. Risk is increasing.";
        else
            insight = "⚖️ News sentiment is neutral. No strong signal.";

        // 🔥 STEP 6: Sort (positive first)
        topArticles.sort((a, b) -> {
            String sa = (String) a.get("sentiment");
            String sb = (String) b.get("sentiment");

            return sb.compareTo(sa); // Positive > Neutral > Negative
        });

        String signal;

        if ("Bullish".equals(overall) && confidence > 60)
            signal = "STRONG BUY";
        else if ("Bullish".equals(overall))
            signal = "BUY";
        else if ("Bearish".equals(overall) && confidence > 60)
            signal = "STRONG SELL";
        else if ("Bearish".equals(overall))
            signal = "SELL";
        else
            signal = "HOLD";

        // 🔥 FINAL RESPONSE (IMPORTANT CHANGE)
        Map<String, Object> response = new HashMap<>();
        response.put("overallSentiment", overall);
        response.put("confidence", Math.round(confidence));
        response.put("insight", insight);
        response.put("news", topArticles);

        return response;
    }
}