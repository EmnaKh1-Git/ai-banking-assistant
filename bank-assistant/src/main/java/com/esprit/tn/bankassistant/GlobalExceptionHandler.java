package com.esprit.tn.bankassistant;

import org.springframework.ai.retry.NonTransientAiException;
import org.springframework.ai.retry.TransientAiException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.ResourceAccessException;
import java.net.SocketTimeoutException;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UnknownClientException.class)
    public ResponseEntity<Map<String, String>> handleUnknownClient(UnknownClientException exception) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", exception.getMessage()));
    }

    @ExceptionHandler(InvalidChatRequestException.class)
    public ResponseEntity<Map<String, String>> handleInvalidRequest(InvalidChatRequestException exception) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", exception.getMessage()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> handleUnreadableRequest() {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", "Le corps de la requête JSON est obligatoire et doit être valide."));
    }

    @ExceptionHandler({
            ResourceAccessException.class,
            NonTransientAiException.class,
            TransientAiException.class,
            SocketTimeoutException.class
    })
    public ResponseEntity<Map<String, String>> handleLlmUnavailable() {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of("error", "Le service Gemini est indisponible. Vérifiez la clé API et les quotas."));
    }
}
