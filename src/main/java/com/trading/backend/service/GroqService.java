package com.trading.backend.service;

import com.trading.backend.provider.AIProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

@Service
public class GroqService implements AIProvider {

    private final WebClient webClient;

    public GroqService(@Value("${groq.api.key}") String apiKey) {
        this.webClient = WebClient.builder()
                .baseUrl("https://api.groq.com/openai/v1/chat/completions")
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .defaultHeader("Content-Type", "application/json")
                .build();
    }

    @Override
    public String askAI(String userMessage) {
        try {
            Map<String, Object> request = Map.of(
                    "model", "llama-3.1-8b-instant", // 🔥 FINAL FIX
                    "messages", List.of(
                            Map.of("role", "system", "content", "You are a stock expert."),
                            Map.of("role", "user", "content", userMessage)
                    ),
                    "temperature", 0.7,
                    "stream", false
            );
            System.out.println("request Going : "+request.toString());
            Map response = webClient.post()
                    .bodyValue(request)
                    .retrieve()
                    .onStatus(status -> status.isError(), res ->
                            res.bodyToMono(String.class)
                                    .map(body -> new RuntimeException("Groq error body: " + body))
                    )
                    .bodyToMono(Map.class)
                    .block();
            System.out.println(response.toString());
            var choices = (java.util.List) response.get("choices");
            var first = (Map) choices.get(0);
            var message = (Map) first.get("message");
            return message.get("content").toString();
        } catch (Exception e) {
            System.out.println("❌ ERROR OCCURRED");
            e.printStackTrace();
            return "⚠️ Groq error: " + e.getMessage();
        }
    }
}

