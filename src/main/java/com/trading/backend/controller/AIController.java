package com.trading.backend.controller;

import com.trading.backend.service.AIService;
import com.trading.backend.service.OpenAIService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin("*")
public class AIController {

    @Autowired
    private AIService aiService;
    // 🔥 1. CHAT API
    @PostMapping("/chat")
    public Map<String, String> chat(@RequestBody Map<String, String> req) {

        try {
            String message = req.get("message");
            System.out.println("message is : "+message);
            String reply = aiService.askAI(message);
            return Map.of("reply", reply);
        } catch (Exception e) {
            return Map.of("reply", "⚠️ Backend error: " + e.getMessage());
        }
    }

    // 🔥 2. SUGGESTIONS API
    @GetMapping("/suggestions")
    public List<String> getSuggestions() {

        // dummy for now (later dynamic)
        return List.of(
                "AAPL - Strong EMA breakout 📈",
                "TSLA - High volume spike 🚀",
                "INFY - RSI oversold 🔻",
                "RELIANCE.NS - Bullish momentum 📊"
        );
    }

    // 🔥 BASIC AI LOGIC (temporary)
    private String generateReply(String msg) {

        msg = msg.toLowerCase();

        if (msg.contains("buy")) {
            return "📈 Market looks bullish, but check RSI & volume before buying.";
        } else if (msg.contains("sell")) {
            return "📉 Consider booking profits if trend is weakening.";
        } else if (msg.contains("best stock")) {
            return "🔥 AAPL and TSLA are trending based on volume and EMA.";
        } else {
            return "🤖 I suggest analyzing EMA, RSI, and volume before decisions.";
        }
    }
}

