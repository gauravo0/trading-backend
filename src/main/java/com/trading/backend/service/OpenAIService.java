package com.trading.backend.service;

import com.trading.backend.provider.AIProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@Service
public class OpenAIService implements AIProvider {

    private final WebClient webClient;

    public OpenAIService(@Value("${openai.api.key}") String apiKey) {
        this.webClient = WebClient.builder()
                .baseUrl("https://api.openai.com/v1/chat/completions")
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .defaultHeader("Content-Type", "application/json")
                .build();
    }

    public String askAI(String userMessage) {

        try {
            Map<String, Object> request = Map.of(
                    "model", "gpt-4.1-mini",
                    "messages", new Object[]{
                            Map.of("role", "system", "content", "You are a stock market expert. Give short and smart answers."),
                            Map.of("role", "user", "content", userMessage)
                    }
            );
            System.out.println("OpenAIService");
            Map response = webClient.post()
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            var choices = (java.util.List) response.get("choices");
            var first = (Map) choices.get(0);
            var message = (Map) first.get("message");

            return message.get("content").toString();

        } catch (Exception e) {
            return "⚠️ AI busy / quota exceeded. Try again in few seconds.";
        }
    }
}
