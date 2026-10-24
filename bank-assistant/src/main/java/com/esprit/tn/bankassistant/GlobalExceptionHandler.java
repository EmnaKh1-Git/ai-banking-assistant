package com.esprit.tn.bankassistant;

import org.springframework.ai.retry.NonTransientAiException;
import org.springframework.ai.retry.TransientAiException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.bind.MissingServletRequestParameterException;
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

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Map<String, String>> handleMissingParameter(
            MissingServletRequestParameterException exception) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", "Le paramètre " + exception.getParameterName() + " est obligatoire."));
    }

    @ExceptionHandler({
            ResourceAccessException.class,
            NonTransientAiException.class,
            TransientAiException.class,
            SocketTimeoutException.class
    })
    public ResponseEntity<Map<String, String>> handleLlmUnavailable() {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of("error", "Le serveur LLM Ollama est injoignable ou indisponible."));
    }
}
