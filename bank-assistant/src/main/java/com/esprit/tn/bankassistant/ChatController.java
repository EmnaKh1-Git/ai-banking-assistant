package com.esprit.tn.bankassistant;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@RestController
@CrossOrigin(originPatterns = {
        "http://localhost:[*]",
        "http://127.0.0.1:[*]"
})
public class ChatController {

    private static final Logger log = LoggerFactory.getLogger(ChatController.class);

    private final ChatClient chatClient;
    private final BankService bankService;

    public ChatController(ChatClient.Builder builder, BankService bankService, BankTools bankTools,
                          ChatMemory chatMemory) {
        this.bankService = bankService;
        this.chatClient = builder
                .defaultSystem(loadSystemPrompt())
                .defaultTools(bankTools)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();
    }

    @PostMapping("/chat")
    public String chat(@RequestBody ChatRequest request) {
        long start = System.nanoTime();
        String clientId = request == null ? null : request.clientId();
        try {
            if (request == null) {
                throw new InvalidChatRequestException("Le corps de la requête est obligatoire.");
            }
            String message = request.message();
            if (message == null || message.isBlank()) {
                throw new InvalidChatRequestException("Le paramètre message ne peut pas être vide.");
            }
            if (message.length() > 2_000) {
                throw new InvalidChatRequestException("Le message ne peut pas dépasser 2000 caractères.");
            }
            if (clientId == null || clientId.isBlank()) {
                throw new InvalidChatRequestException("Le paramètre clientId est obligatoire.");
            }
            bankService.requireKnownClient(clientId);

            return chatClient.prompt()
                    .user(message)
                    .advisors(advisors -> advisors.param(ChatMemory.CONVERSATION_ID, clientId))
                    .call()
                    .content();
        }
        finally {
            log.info("/chat terminé en {} ms", elapsedMillis(start));
        }
    }

    private long elapsedMillis(long start) {
        return (System.nanoTime() - start) / 1_000_000;
    }

    private String loadSystemPrompt() {
        try {
            return StreamUtils.copyToString(
                    new ClassPathResource("prompts/system-prompt.txt").getInputStream(),
                    StandardCharsets.UTF_8
            );
        }
        catch (IOException exception) {
            throw new IllegalStateException("Impossible de charger le prompt système.", exception);
        }
    }
}