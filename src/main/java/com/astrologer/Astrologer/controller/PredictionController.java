package com.astrologer.Astrologer.controller;

import com.astrologer.Astrologer.service.AiService;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class PredictionController {

    @Autowired
    private AiService aiService;

    @PostMapping("/predict")
    public ResponseEntity<?> predict(@RequestBody Map<String, Object> body) {
        try {
            Object kundli = body.get("kundli");
            String question = (String) body.getOrDefault("question", "Give prediction");
            String language = (String) body.getOrDefault("language", "English");

            String prompt = buildPrompt(kundli, question, language);

            String raw = aiService.askModel(prompt);
            String text = aiService.extract(raw);

            // CLEAN JSON (important)
            String clean = cleanupJson(text);

            try {
                return ResponseEntity.ok(
                        Map.of("ok", true, "prediction", new JSONObject(clean).toMap())
                );
            } catch (Exception e) {
                return ResponseEntity.ok(
                        Map.of("ok", false, "clean_text", clean, "provider_json", raw)
                );
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("error", ex.getMessage()));
        }
    }

    // Clean ```json … ``` wrappers
    private String cleanupJson(String raw) {
        return raw
                .replace("```json", "")
                .replace("```", "")
                .trim();
    }

    private String buildPrompt(Object kundli, String question, String language) {

        String schema = """
                Return ONLY valid JSON with these fields:
                {
                  "summary": "short 2-3 lines",
                  "detailed": "detailed explanation in paragraphs",
                  "timing": { 
                      "short_term": "...", 
                      "mid_term": "...", 
                      "long_term": "..." 
                  },
                  "advice": ["remedy 1", "remedy 2"],
                  "confidence": "low/medium/high"
                }
                """;

        String base = "You are an expert Vedic astrologer. Analyze the kundli and answer the user's question.\n";
        base += "Language: " + language + "\n";
        base += "User Question: " + question + "\n\n";
        base += "Kundli JSON:\n" + kundli.toString() + "\n\n";
        base += schema + "\n";
        base += "Return ONLY JSON. No extra text, no explanation outside JSON.";

        return base;
    }
}
