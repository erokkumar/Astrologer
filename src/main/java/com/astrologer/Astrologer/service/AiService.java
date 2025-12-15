package com.astrologer.Astrologer.service;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class AiService {

        @Value("${gemini.api.key}")
        private String apiKey;

        private final RestTemplate rest = new RestTemplate();

        private final String endpoint =
                "https://generativelanguage.googleapis.com/v1/models/gemini-2.5-flash:generateContent";

        public String askModel(String prompt) {

                JSONObject textPart = new JSONObject()
                        .put("text", prompt);

                JSONObject content = new JSONObject()
                        .put("parts", new JSONArray().put(textPart));

                JSONObject request = new JSONObject()
                        .put("contents", new JSONArray().put(content));

                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);

                HttpEntity<String> entity = new HttpEntity<>(request.toString(), headers);

                String url = endpoint + "?key=" + apiKey;

                try {
                        ResponseEntity<String> response =
                                rest.exchange(url, HttpMethod.POST, entity, String.class);
                        return response.getBody();
                } catch (Exception e) {
                        System.err.println("Gemini API Error: " + e.getMessage());
                        if (e instanceof org.springframework.web.client.HttpStatusCodeException) {
                                System.err.println("Response Body: " +
                                        ((org.springframework.web.client.HttpStatusCodeException) e)
                                                .getResponseBodyAsString());
                        }
                        throw e;
                }
        }

        public String extract(String json) {
                try {
                        JSONObject root = new JSONObject(json);
                        return root.getJSONArray("candidates")
                                .getJSONObject(0)
                                .getJSONObject("content")
                                .getJSONArray("parts")
                                .getJSONObject(0)
                                .getString("text");
                } catch (Exception e) {
                        return json;
                }
        }
}
