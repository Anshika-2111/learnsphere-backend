package com.learnsphere.backend.service;

import com.learnsphere.backend.dto.MlAnalysisResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@Component
public class ResumeMlClient {

    public record Req(String text, String targetRole, int pageCount) {}

    private final RestClient client;

    public ResumeMlClient(@Value("${app.ml.url:http://localhost:8001}") String baseUrl) {
        this.client = RestClient.builder().baseUrl(baseUrl).build();
    }

    public MlAnalysisResult analyze(String text, String targetRole, int pageCount) {
        try {
            return client.post().uri("/analyze")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new Req(text, targetRole, pageCount))
                    .retrieve()
                    .body(MlAnalysisResult.class);
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Resume ML service unavailable (is it running on port 8001?): " + e.getMessage());
        }
    }
}