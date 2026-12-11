package com.learnsphere.backend.llm;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@Component
public class GroqChatClient {

    private static final String URL = "https://api.groq.com/openai/v1/chat/completions";

    private final RestClient client;
    private final String model;

    public GroqChatClient(@Value("${app.groq.api-key}") String apiKey,
                          @Value("${app.groq.model}") String model) {
        this.model = model;
        this.client = RestClient.builder()
                .baseUrl(URL)
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .build();
    }

    public String chat(List<Map<String, String>> messages) {
        Map<String, Object> body = Map.of(
                "model", model,
                "messages", messages,
                "temperature", 0.6,
                "max_completion_tokens", 2048);
        try {
            Map<?, ?> res = client.post()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(Map.class);
            List<?> choices = (List<?>) res.get("choices");
            Map<?, ?> msg = (Map<?, ?>) ((Map<?, ?>) choices.get(0)).get("message");
            return String.valueOf(msg.get("content")).trim();
        } catch (RestClientException | NullPointerException | ClassCastException e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "LLM call failed: " + e.getMessage());
        }
    }
}