package com.trading.backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class AIService {

    private final OpenAIService openAIService;
    private final GroqService groqService;

    @Value("${ai.provider}")
    private String provider;

    public AIService(OpenAIService openAIService, GroqService groqService) {
        this.openAIService = openAIService;
        this.groqService = groqService;
    }

    public String askAI(String message) {

        if ("openai".equalsIgnoreCase(provider)) {
            return openAIService.askAI(message);
        } else if ("groq".equalsIgnoreCase(provider)) {
            return groqService.askAI(message);
        }

        return "⚠️ Invalid AI provider config";
    }

    public String analyzeSentiment(String text) {
        String prompt = "Classify stock market sentiment for this headline strictly as Positive, Negative, or Neutral. No explanation:\n" + text;
        return askAI(prompt);
    }
}
