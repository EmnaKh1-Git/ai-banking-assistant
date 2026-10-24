package com.esprit.tn.bankassistant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class AiHealthController {

    private final RestClient ollamaClient;
    private final String model;

    public AiHealthController(
            RestClient.Builder restClientBuilder,
            @Value("${spring.ai.ollama.base-url:http://localhost:11434}") String baseUrl,
            @Value("${spring.ai.ollama.chat.model}") String model) {
        this.ollamaClient = restClientBuilder.baseUrl(baseUrl).build();
        this.model = model;
    }

    @GetMapping("/health-ai")
    public ResponseEntity<Map<String, String>> health() {
        try {
            ollamaClient.get()
                    .uri("/api/tags")
                    .retrieve()
                    .toBodilessEntity();
            return ResponseEntity.ok(Map.of(
                    "status", "UP",
                    "model", model
            ));
        }
        catch (RestClientException exception) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of(
                            "status", "DOWN",
                            "model", model,
                            "error", "Ollama est injoignable."
                    ));
        }
    }
}
