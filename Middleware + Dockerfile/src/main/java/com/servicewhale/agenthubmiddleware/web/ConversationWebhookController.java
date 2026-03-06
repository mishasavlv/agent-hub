package com.servicewhale.agenthubmiddleware.web;

import com.servicewhale.agenthubmiddleware.service.ConversationWebhookService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/chatwoot-webhook")
public class ConversationWebhookController {

    private static final Logger log = LoggerFactory.getLogger(ConversationWebhookController.class);

    private final ConversationWebhookService conversationWebhookService;

    public ConversationWebhookController(ConversationWebhookService conversationWebhookService) {
        this.conversationWebhookService = conversationWebhookService;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> handleWebhook(@RequestBody Map<String, Object> payload) {
        log.info("[ConversationWebhookController] POST /chatwoot-webhook payload={}", payload);
        Map<String, Object> response = conversationWebhookService.handleChatwootWebhook(payload);
        log.info("[ConversationWebhookController] response={}", response);
        return ResponseEntity.ok(response);
    }
}

