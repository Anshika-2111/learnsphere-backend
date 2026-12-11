package com.learnsphere.backend.llm;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;


import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class GroqService {

    private final RestClient restClient;

    @Value("${app.groq.api-key}")
    private String apiKey;

    @Value("${app.groq.model}")
    private String model;

    public GroqService(@Value("${app.groq.api-url}") String apiUrl, RestClient.Builder builder) {
        this.restClient = builder.baseUrl(apiUrl).build();
    }

    public String generateResponse(String systemPrompt, String userMessage) {
        if (apiKey == null || apiKey.isBlank()) {
            return "Groq API key is not configured. Please add app.groq.api-key to application.properties.";
        }

        try {
            Map<String, Object> requestBody = Map.of(
                    "model", model,
                    "messages", List.of(
                            Map.of("role", "system", "content", systemPrompt),
                            Map.of("role", "user", "content", userMessage)
                    ),
                    "temperature", 0.7,
                    "max_tokens", 2000
            );
Map<String, Object> response = restClient.post()
        .header("Authorization", "Bearer " + apiKey)
        .header("Content-Type", "application/json")
        .body(requestBody)
        .retrieve()
        .body(new ParameterizedTypeReference<Map<String, Object>>() {});
         
            return extractContent(response);

        } catch (Exception e) {
            log.error("Groq API call failed: {}", e.getMessage());
            return "Sorry, I could not generate a response right now. Please try again.";
        }
    }

    @SuppressWarnings("unchecked")
    private String extractContent(Map<String, Object> response) {
        if (response == null || !response.containsKey("choices")) {
            return "I could not generate a response. Please try again with more detail.";
        }

        List<Map<String, Object>> choices = (List<Map<String, Object>>) response.get("choices");
        if (choices.isEmpty()) {
            return "I could not generate a response. Please try again with more detail.";
        }

        Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
        return (String) message.get("content");
    }
}