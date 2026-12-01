package com.esprit.tn.bankassistant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.Map;

@RestController
public class AiHealthController {

    private final RestClient geminiClient;
    private final String apiKey;
    private final String model;

    public AiHealthController(
            @Value("${spring.ai.google.genai.api-key:}") String apiKey,
            @Value("${spring.ai.google.genai.chat.model}") String model) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(5));
        requestFactory.setReadTimeout(Duration.ofSeconds(10));
        this.geminiClient = RestClient.builder()
                .baseUrl("https://generativelanguage.googleapis.com")
                .requestFactory(requestFactory)
                .build();
        this.apiKey = apiKey;
        this.model = model;
    }

    @GetMapping("/health-ai")
    public ResponseEntity<Map<String, String>> health() {
        if (apiKey.isBlank()) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of(
                            "status", "DOWN",
                            "provider", "Gemini",
                            "model", model,
                            "error", "La variable d'environnement GOOGLE_API_KEY n'est pas configurée."
                    ));
        }

        try {
            geminiClient.get()
                    .uri("/v1beta/models/{model}", model)
                    .header("x-goog-api-key", apiKey)
                    .retrieve()
                    .toBodilessEntity();
            return ResponseEntity.ok(Map.of(
                    "status", "UP",
                    "provider", "Gemini",
                    "model", model
            ));
        }
        catch (RestClientException exception) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of(
                            "status", "DOWN",
                            "provider", "Gemini",
                            "model", model,
                            "error", "Gemini est indisponible. Vérifiez la clé API, le modèle et les quotas."
                    ));
        }
    }
}
